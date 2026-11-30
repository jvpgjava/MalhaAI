package br.edu.malhaai.domain.model;

import br.edu.malhaai.domain.exception.PreRequisitoInvalidoException;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GrafoCurricularTest {

    @Test
    void deveRejeitarAutoDependencia() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Introdução", 1, 60));

        assertThatThrownBy(() -> grafo.adicionarAresta(1L, 1L))
                .isInstanceOf(PreRequisitoInvalidoException.class);
    }

    @Test
    void deveRemoverConcluidasELiberarDependentesComoFontes() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Introdução", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Programação I", 2, 90));
        grafo.adicionarDisciplina(new Disciplina(3L, "Estruturas de Dados", 3, 90));
        grafo.adicionarAresta(1L, 2L);
        grafo.adicionarAresta(2L, 3L);

        GrafoCurricular restante = grafo.removerConcluidas(Set.of(1L));

        assertThat(restante.getNos().keySet()).containsExactlyInAnyOrder(2L, 3L);
        assertThat(restante.preRequisitosDe(2L)).isEmpty();
        assertThat(restante.preRequisitosDe(3L)).containsExactly(2L);
        assertThat(restante.fontesIniciais()).containsExactly(2L);
    }

    @Test
    void deveFiltrarApenasDisciplinasOfertadasPreservandoArestasInternas() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Introdução", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Programação I", 2, 90));
        grafo.adicionarDisciplina(new Disciplina(3L, "Estruturas de Dados", 3, 90));
        grafo.adicionarAresta(1L, 2L);
        grafo.adicionarAresta(2L, 3L);

        GrafoCurricular filtrado = grafo.filtrarPorOfertadas(Set.of(1L, 3L));

        assertThat(filtrado.getNos().keySet()).containsExactlyInAnyOrder(1L, 3L);
        assertThat(filtrado.dependentesDe(1L)).isEmpty();
        assertThat(filtrado.preRequisitosDe(3L)).isEmpty();
    }
}
