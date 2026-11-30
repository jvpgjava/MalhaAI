package br.edu.malhaai.domain.service;

import br.edu.malhaai.domain.exception.GrafoCiclicoException;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.GrafoCurricular;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KahnOrdenacaoTopologicaTest {

    private final KahnOrdenacaoTopologica kahn = new KahnOrdenacaoTopologica();

    @Test
    void deveOrdenarGrafoAciclicoRespeitandoPreRequisitos() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Intro", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Cálculo I", 1, 90));
        grafo.adicionarDisciplina(new Disciplina(3L, "Prog I", 2, 90));
        grafo.adicionarDisciplina(new Disciplina(4L, "ED", 3, 90));
        grafo.adicionarAresta(1L, 3L);
        grafo.adicionarAresta(3L, 4L);
        grafo.adicionarAresta(2L, 4L);

        List<Long> ordem = kahn.ordenar(grafo);

        assertThat(ordem).containsExactly(1L, 2L, 3L, 4L);
        assertThat(ordem.indexOf(1L)).isLessThan(ordem.indexOf(3L));
        assertThat(ordem.indexOf(3L)).isLessThan(ordem.indexOf(4L));
        assertThat(ordem.indexOf(2L)).isLessThan(ordem.indexOf(4L));
    }

    @Test
    void deveDetectarCicloELancarExcecaoTratada() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Disciplina A", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Disciplina B", 2, 60));
        grafo.adicionarDisciplina(new Disciplina(3L, "Disciplina C", 3, 60));
        grafo.adicionarAresta(1L, 2L);
        grafo.adicionarAresta(2L, 3L);
        grafo.adicionarAresta(3L, 1L);

        assertThatThrownBy(() -> kahn.ordenar(grafo))
                .isInstanceOf(GrafoCiclicoException.class)
                .hasMessageContaining("Ciclo");
    }

    @Test
    void deveRetornarListaVaziaParaGrafoVazio() {
        assertThat(kahn.ordenar(new GrafoCurricular())).isEmpty();
    }
}
