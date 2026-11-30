package br.edu.malhaai.infrastructure.adapter.out.ai;

import br.edu.malhaai.domain.model.OrientacaoEstruturada;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

class JacksonOrientacaoJsonParserAdapterTest {

    private final JacksonOrientacaoJsonParserAdapter parser =
            new JacksonOrientacaoJsonParserAdapter(new ObjectMapper());

    @Test
    void deveExtrairJsonComFenceMarkdown() {
        String resposta = """
                ```json
                {
                  "resumo": "Comece por Introdução à Computação.",
                  "ordemSugerida": ["Introdução à Computação", "Programação I"],
                  "disciplinas": [
                    {"nome": "Introdução à Computação", "porqueNessaOrdem": "Base inicial.", "sobre": "Fundamentos."}
                  ],
                  "proximosPassos": ["Matricular em Introdução"],
                  "alertas": []
                }
                ```
                """;

        OrientacaoEstruturada resultado = parser.extrair(resposta, "fallback");

        assertThat(resultado.estruturado()).isTrue();
        assertThat(resultado.resumo()).isEqualTo("Comece por Introdução à Computação.");
        assertThat(resultado.ordemSugerida()).containsExactly("Introdução à Computação", "Programação I");
        assertThat(resultado.disciplinas()).hasSize(1);
    }

    @Test
    void deveRetornarFallbackQuandoRespostaNaoEhJson() {
        OrientacaoEstruturada resultado = parser.extrair("texto livre sem json", "resumo fallback");

        assertThat(resultado.estruturado()).isFalse();
        assertThat(resultado.resumo()).isEqualTo("texto livre sem json");
    }
}
