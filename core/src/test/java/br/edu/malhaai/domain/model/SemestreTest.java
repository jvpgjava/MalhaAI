package br.edu.malhaai.domain.model;

import br.edu.malhaai.domain.exception.SemestreInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SemestreTest {

    @ParameterizedTest
    @ValueSource(strings = {"2026.1", "2026/1", "2026-1", " 2026.1 ", "2026 1"})
    void deveNormalizarFormatosValidosParaCanonico(String entrada) {
        Semestre semestre = Semestre.de(entrada);
        assertThat(semestre.valor()).isEqualTo("2026.1");
        assertThat(semestre.variantes()).containsExactlyInAnyOrder("2026.1", "2026/1", "2026-1");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "2026.3", "26.1", "2026.0", "abcd"})
    void deveRejeitarSemestresInvalidos(String entrada) {
        assertThatThrownBy(() -> Semestre.de(entrada))
                .isInstanceOf(SemestreInvalidoException.class);
    }

    @Test
    void deveRetornarOptionalVazioQuandoEntradaEmBranco() {
        assertThat(Semestre.deOpcional(null)).isEmpty();
        assertThat(Semestre.deOpcional("   ")).isEmpty();
        assertThat(Semestre.deOpcional("2026/2")).contains(Semestre.de("2026.2"));
    }
}
