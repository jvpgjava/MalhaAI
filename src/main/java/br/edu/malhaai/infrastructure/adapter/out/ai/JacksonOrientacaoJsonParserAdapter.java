package br.edu.malhaai.infrastructure.adapter.out.ai;

import br.edu.malhaai.application.port.out.OrientacaoJsonParserPort;
import br.edu.malhaai.domain.model.DisciplinaOrientacao;
import br.edu.malhaai.domain.model.OrientacaoEstruturada;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class JacksonOrientacaoJsonParserAdapter implements OrientacaoJsonParserPort {

    private static final Pattern FENCE = Pattern.compile(
            "```(?:json)?\\s*([\\s\\S]*?)```",
            Pattern.CASE_INSENSITIVE
    );

    private final ObjectMapper objectMapper;

    public JacksonOrientacaoJsonParserAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public OrientacaoEstruturada extrair(String bruto, String fallbackResumo) {
        String limpo = limpar(bruto);
        try {
            JsonNode root = objectMapper.readTree(limpo);
            if (root == null || !root.isObject()) {
                return fallback(limpo, fallbackResumo);
            }
            String resumo = texto(root, "resumo");
            if (resumo == null || resumo.isBlank()) {
                resumo = fallbackResumo;
            }
            return new OrientacaoEstruturada(
                    resumo,
                    lista(root, "ordemSugerida"),
                    disciplinas(root),
                    lista(root, "proximosPassos"),
                    lista(root, "alertas"),
                    true
            );
        } catch (RuntimeException ignored) {
            return fallback(limpo, fallbackResumo);
        }
    }

    private static OrientacaoEstruturada fallback(String limpo, String fallbackResumo) {
        String texto = limpo == null || limpo.isBlank() ? fallbackResumo : limpo;
        return new OrientacaoEstruturada(texto, List.of(), List.of(), List.of(), List.of(), false);
    }

    private static String limpar(String bruto) {
        if (bruto == null) {
            return "";
        }
        String trimmed = bruto.trim();
        Matcher matcher = FENCE.matcher(trimmed);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return trimmed.substring(start, end + 1).trim();
        }
        return trimmed;
    }

    private static List<DisciplinaOrientacao> disciplinas(JsonNode root) {
        JsonNode array = root.get("disciplinas");
        if (array == null || !array.isArray()) {
            return List.of();
        }
        List<DisciplinaOrientacao> out = new ArrayList<>();
        for (JsonNode item : array) {
            String nome = texto(item, "nome");
            if (nome == null || nome.isBlank()) {
                continue;
            }
            String porque = texto(item, "porqueNessaOrdem");
            if (porque == null || porque.isBlank()) {
                porque = texto(item, "porque");
            }
            String sobre = texto(item, "sobre");
            out.add(new DisciplinaOrientacao(
                    nome.trim(),
                    porque == null ? "" : porque.trim(),
                    sobre == null ? "" : sobre.trim()
            ));
        }
        return List.copyOf(out);
    }

    private static String texto(JsonNode root, String field) {
        JsonNode node = root.get(field);
        return node == null || node.isNull() ? null : node.asString();
    }

    private static List<String> lista(JsonNode root, String field) {
        JsonNode array = root.get(field);
        if (array == null || !array.isArray()) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (JsonNode item : array) {
            String valor = item.asString("").trim();
            if (!valor.isBlank()) {
                out.add(valor);
            }
        }
        return List.copyOf(out);
    }
}
