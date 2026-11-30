package br.edu.malhaai.infrastructure.adapter.out.ai;

import br.edu.malhaai.application.port.out.EmbeddingPort;
import br.edu.malhaai.domain.exception.LlmIndisponivelException;
import br.edu.malhaai.infrastructure.config.MalhaAiProperties;
import br.edu.malhaai.infrastructure.config.MalhaAiProperties.EmbeddingProperties;
import jakarta.annotation.PreDestroy;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OnnxLocalEmbeddingAdapter implements EmbeddingPort {

    private static final String QUERY_PREFIX = "query: ";
    private static final String PASSAGE_PREFIX = "passage: ";

    private final EmbeddingProperties properties;
    private volatile TransformersEmbeddingModel model;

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
            float[] vetor = obterModelo().embed(entrada);
            if (vetor == null || vetor.length != properties.dimensions()) {
                int atual = vetor == null ? 0 : vetor.length;
                throw new LlmIndisponivelException(
                        "Dimensão de embedding incompatível: esperado " + properties.dimensions() + ", obtido " + atual
                );
            }
            return vetor;
        } catch (LlmIndisponivelException e) {
            throw e;
        } catch (Exception e) {
            throw new LlmIndisponivelException("Serviço de embedding ONNX local indisponível", e);
        }
    }

    private TransformersEmbeddingModel obterModelo() throws Exception {
        TransformersEmbeddingModel local = this.model;
        if (local != null) {
            return local;
        }
        synchronized (this) {
            if (this.model == null) {
                TransformersEmbeddingModel novo = new TransformersEmbeddingModel();
                novo.setModelResource(properties.modelUri());
                novo.setTokenizerResource(properties.tokenizerUri());
                novo.setTokenizerOptions(Map.of("padding", "true", "truncation", "true"));
                novo.afterPropertiesSet();
                this.model = novo;
            }
            return this.model;
        }
    }

    @PreDestroy
    public void close() {
        TransformersEmbeddingModel local = this.model;
        if (local != null) {
            try {
                local.close();
            } catch (Exception ignored) {
            }
        }
    }

    private static String sanitizar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
