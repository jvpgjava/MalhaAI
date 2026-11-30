package br.edu.malhaai.domain.service;

import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.GrafoCurricular;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DijkstraMenorCaminhoTest {

    private final DijkstraMenorCaminho dijkstra = new DijkstraMenorCaminho();

    @Test
    void deveEscolherMenorCaminhoQuandoHaMultiplasRotas() {
        GrafoCurricular grafo = new GrafoCurricular();
        for (long i = 1; i <= 5; i++) {
            grafo.adicionarDisciplina(new Disciplina(i, "Disc " + i, (int) i, 60));
        }
        grafo.adicionarAresta(1L, 2L);
        grafo.adicionarAresta(2L, 3L);
        grafo.adicionarAresta(3L, 5L);
        grafo.adicionarAresta(1L, 4L);
        grafo.adicionarAresta(4L, 5L);

        List<Long> caminho = dijkstra.buscar(grafo, Set.of(1L), 5L);

        assertThat(caminho).containsExactly(1L, 4L, 5L);
    }

    @Test
    void deveEscolherOrigemMaisProximaEmBuscaMultiFonte() {
        GrafoCurricular grafo = new GrafoCurricular();
        for (long i = 1; i <= 4; i++) {
            grafo.adicionarDisciplina(new Disciplina(i, "Disc " + i, (int) i, 60));
        }
        grafo.adicionarAresta(1L, 2L);
        grafo.adicionarAresta(2L, 3L);
        grafo.adicionarAresta(3L, 4L);

        List<Long> caminho = dijkstra.buscar(grafo, Set.of(1L, 3L), 4L);

        assertThat(caminho).containsExactly(3L, 4L);
    }

    @Test
    void deveRetornarListaVaziaQuandoDestinoInalcancavel() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Disciplina A", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Disciplina B", 2, 60));

        assertThat(dijkstra.buscar(grafo, Set.of(1L), 2L)).isEmpty();
    }

    @Test
    void deveRetornarApenasDestinoQuandoJaConstaNasOrigens() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Disciplina A", 1, 60));

        assertThat(dijkstra.buscar(grafo, Set.of(1L), 1L)).containsExactly(1L);
    }
}
