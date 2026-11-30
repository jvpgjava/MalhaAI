package br.edu.malhaai.infrastructure.adapter.out.ai;

import ai.djl.huggingface.tokenizers.Encoding;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OnnxValue;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import br.edu.malhaai.application.port.out.EmbeddingPort;
import br.edu.malhaai.domain.exception.LlmIndisponivelException;
import br.edu.malhaai.infrastructure.config.MalhaAiProperties;
import br.edu.malhaai.infrastructure.config.MalhaAiProperties.EmbeddingProperties;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.LongBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
public class OnnxLocalEmbeddingAdapter implements EmbeddingPort {

    private static final Logger log = LoggerFactory.getLogger(OnnxLocalEmbeddingAdapter.class);
    private static final String QUERY_PREFIX = "query: ";
    private static final String PASSAGE_PREFIX = "passage: ";

    private final EmbeddingProperties properties;
    private volatile RuntimeState state;

    public OnnxLocalEmbeddingAdapter(MalhaAiProperties properties) {
        this.properties = properties.ai().embedding();
    }

    @Override
    public float[] embedQuery(String texto) {
        return gerarEmbedding(QUERY_PREFIX + sanitizar(texto));
    }

    @Override
    public float[] embedPassage(String texto) {
        return gerarEmbedding(PASSAGE_PREFIX + sanitizar(texto));
    }

    private float[] gerarEmbedding(String entrada) {
        try {
            RuntimeState runtime = obterRuntime();
            Encoding encoding = runtime.tokenizer().encode(entrada);
            long[] ids = encoding.getIds();
            long[] mask = encoding.getAttentionMask();
            long[] typeIds = encoding.getTypeIds();
            long[] shape = new long[]{1, ids.length};

            Map<String, OnnxTensor> inputs = new HashMap<>();
            try (OnnxTensor inputIdsTensor = OnnxTensor.createTensor(runtime.environment(), LongBuffer.wrap(ids), shape);
                 OnnxTensor attentionMaskTensor = OnnxTensor.createTensor(runtime.environment(), LongBuffer.wrap(mask), shape)) {

                inputs.put("input_ids", inputIdsTensor);
                inputs.put("attention_mask", attentionMaskTensor);

                OnnxTensor tokenTypeTensor = null;
                try {
                    Set<String> inputNames = runtime.session().getInputNames();
                    if (inputNames.contains("token_type_ids")) {
                        tokenTypeTensor = OnnxTensor.createTensor(runtime.environment(), LongBuffer.wrap(typeIds), shape);
                        inputs.put("token_type_ids", tokenTypeTensor);
                    }

                    try (OrtSession.Result result = runtime.session().run(inputs)) {
                        float[][][] hiddenStates = extrairHiddenStates(result);
                        float[] vetor = meanPoolAndNormalize(hiddenStates, mask);
                        if (vetor.length != properties.dimensions()) {
                            throw new LlmIndisponivelException(
                                    "Dimensão de embedding incompatível: esperado "
                                            + properties.dimensions() + ", obtido " + vetor.length
                            );
                        }
                        return vetor;
                    }
                } finally {
                    if (tokenTypeTensor != null) {
                        tokenTypeTensor.close();
                    }
                }
            }
        } catch (LlmIndisponivelException e) {
            throw e;
        } catch (Exception | LinkageError | OutOfMemoryError e) {
            log.warn("Falha no serviço de embedding ONNX local: {}", e.getMessage());
            throw new LlmIndisponivelException("Serviço de embedding ONNX local indisponível", e);
        }
    }

    private RuntimeState obterRuntime() throws Exception {
        RuntimeState local = this.state;
        if (local != null) {
            return local;
        }
        synchronized (this) {
            if (this.state == null) {
                Path cacheDir = resolverDiretorioCache();
                Path tokenizerPath = garantirArquivoLocal(properties.tokenizerUri(), cacheDir, "tokenizer.json");
                Path modelPath = garantirArquivoLocal(properties.modelUri(), cacheDir, "model.onnx");

                HuggingFaceTokenizer tokenizer = HuggingFaceTokenizer.newInstance(
                        tokenizerPath,
                        Map.of("padding", "true", "truncation", "true", "maxLength", "512")
                );

                OrtEnvironment environment = OrtEnvironment.getEnvironment();
                OrtSession.SessionOptions options = new OrtSession.SessionOptions();
                options.setIntraOpNumThreads(2);
                options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.BASIC_OPT);

                try {
                    OrtSession session = environment.createSession(modelPath.toString(), options);
                    this.state = new RuntimeState(environment, session, tokenizer);
                } finally {
                    options.close();
                }
            }
            return this.state;
        }
    }

    private Path resolverDiretorioCache() throws IOException {
        String home = System.getProperty("user.home");
        Path base = (home != null && !home.isBlank())
                ? Path.of(home, ".cache", "malhaai-onnx")
                : Path.of(System.getProperty("java.io.tmpdir"), "malhaai-onnx");
        String hash = hashCurto(properties.modelUri() + "|" + properties.tokenizerUri());
        Path dir = base.resolve(hash);
        Files.createDirectories(dir);
        return dir;
    }

    private Path garantirArquivoLocal(String uriStr, Path cacheDir, String nomeArquivo) throws IOException, InterruptedException {
        URI uri = URI.create(uriStr);
        if ("file".equalsIgnoreCase(uri.getScheme())) {
            return Path.of(uri);
        }
        Path destino = cacheDir.resolve(nomeArquivo);
        if (Files.isRegularFile(destino) && Files.size(destino) > 0) {
            return destino;
        }

        log.info("Baixando artefato ONNX {} para {}", uriStr, destino);
        Path temporario = cacheDir.resolve(nomeArquivo + ".part");
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofMinutes(5))
                .header("User-Agent", "MalhaAI/1.0")
                .GET()
                .build();
        HttpResponse<Path> response = client.send(request, HttpResponse.BodyHandlers.ofFile(temporario));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            Files.deleteIfExists(temporario);
            throw new IOException("Falha ao baixar " + uriStr + " (HTTP " + response.statusCode() + ")");
        }
        Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
        return destino;
    }

    private static float[][][] extrairHiddenStates(OrtSession.Result result) throws Exception {
        Optional<OnnxValue> named = result.get("last_hidden_state");
        OnnxValue output = named.orElse(result.get(0));
        Object value = output.getValue();
        if (value instanceof float[][][] tensor3d) {
            return tensor3d;
        }
        throw new LlmIndisponivelException("Saída ONNX inesperada: " + value.getClass().getSimpleName());
    }

    static float[] meanPoolAndNormalize(float[][][] hiddenStates, long[] attentionMask) {
        if (hiddenStates == null || hiddenStates.length == 0 || hiddenStates[0].length == 0) {
            throw new IllegalArgumentException("Tensor de saída ONNX vazio");
        }
        float[][] tokens = hiddenStates[0];
        int seqLen = Math.min(tokens.length, attentionMask.length);
        int dim = tokens[0].length;
        double[] soma = new double[dim];
        double totalPeso = 0.0;

        for (int t = 0; t < seqLen; t++) {
            if (attentionMask[t] <= 0) {
                continue;
            }
            totalPeso += 1.0;
            float[] vetorToken = tokens[t];
            for (int d = 0; d < dim; d++) {
                soma[d] += vetorToken[d];
            }
        }

        float[] media = new float[dim];
        if (totalPeso > 0.0) {
            double normaQuadrada = 0.0;
            for (int d = 0; d < dim; d++) {
                double m = soma[d] / totalPeso;
                media[d] = (float) m;
                normaQuadrada += m * m;
            }
            double norma = Math.sqrt(normaQuadrada);
            if (norma > 1e-12) {
                for (int d = 0; d < dim; d++) {
                    media[d] = (float) (media[d] / norma);
                }
            }
        }
        return media;
    }

    private static String hashCurto(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest).substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            return Integer.toHexString(texto.hashCode());
        }
    }

    @PreDestroy
    public void close() {
        RuntimeState local = this.state;
        if (local != null) {
            try {
                local.session().close();
            } catch (Exception ignored) {
            }
            try {
                local.tokenizer().close();
            } catch (Exception ignored) {
            }
        }
    }

    private static String sanitizar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    private record RuntimeState(
            OrtEnvironment environment,
            OrtSession session,
            HuggingFaceTokenizer tokenizer
    ) {
    }
}
