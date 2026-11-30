package br.edu.malhaai.domain.policy;

import br.edu.malhaai.domain.model.ConflitoHorario;
import br.edu.malhaai.domain.model.ElegibilidadeRea;
import br.edu.malhaai.domain.model.MotivoRea;
import br.edu.malhaai.domain.model.Semestre;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RegraElegibilidadeReaTest {

    private final RegraElegibilidadeRea regra = new RegraElegibilidadeRea();

    @Test
    void deveSinalizarNaoOfertadaQuandoFaltamUmaOuDuasDisciplinas() {
        Set<Long> todas = Set.of(1L, 2L, 3L, 4L);
        Set<Long> concluidas = Set.of(1L, 2L, 3L);
        Set<Long> ofertadas = Set.of(1L, 2L, 3L);

        List<ElegibilidadeRea> resultado = regra.avaliar(todas, concluidas, ofertadas, List.of());

        assertThat(resultado).containsExactly(new ElegibilidadeRea(4L, MotivoRea.NAO_OFERTADA));
    }

    @Test
    void deveSinalizarConflitoDeHorarioEntreDuasPendencias() {
        Set<Long> todas = Set.of(1L, 2L, 3L, 4L);
        Set<Long> concluidas = Set.of(1L, 2L);
        Set<Long> ofertadas = Set.of(1L, 2L, 3L, 4L);
        List<ConflitoHorario> conflitos = List.of(
                new ConflitoHorario(1L, 3L, 4L, Semestre.de("2026.1"))
        );

        List<ElegibilidadeRea> resultado = regra.avaliar(todas, concluidas, ofertadas, conflitos);

        assertThat(resultado).containsExactlyInAnyOrder(
                new ElegibilidadeRea(3L, MotivoRea.CONFLITO_HORARIO),
                new ElegibilidadeRea(4L, MotivoRea.CONFLITO_HORARIO)
        );
    }

    @Test
    void naoDeveDispararQuandoFaltamTresOuMaisDisciplinas() {
        Set<Long> todas = Set.of(1L, 2L, 3L, 4L);
        Set<Long> concluidas = Set.of(1L);
        Set<Long> ofertadas = Set.of(1L);

        List<ElegibilidadeRea> resultado = regra.avaliar(todas, concluidas, ofertadas, List.of());

        assertThat(resultado).isEmpty();
    }

    @Test
    void naoDeveDispararQuandoAlunoJaConcluiuTudo() {
        Set<Long> todas = Set.of(1L, 2L);
        List<ElegibilidadeRea> resultado = regra.avaliar(todas, todas, Set.of(), List.of());

        assertThat(resultado).isEmpty();
    }
}
