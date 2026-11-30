package br.edu.malhaai.domain.service;

import br.edu.malhaai.domain.exception.GrafoCiclicoException;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.GrafoCurricular;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CaminhoCriticoDpCalculatorTest {

    private final CaminhoCriticoDpCalculator calculator =
            new CaminhoCriticoDpCalculator(new KahnOrdenacaoTopologica());

    @Test
    void deveCalcularConvergenciaDeDoisPreRequisitosEmSemestresDiferentes() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Base A", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Base B", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(3L, "Intermediária", 2, 60));
        grafo.adicionarDisciplina(new Disciplina(4L, "Convergência", 3, 60));
        grafo.adicionarAresta(1L, 4L);
        grafo.adicionarAresta(2L, 3L);
        grafo.adicionarAresta(3L, 4L);

        CaminhoCriticoResultado resultado = calculator.calcular(grafo);

        assertThat(resultado.totalSemestres()).isEqualTo(3);
        assertThat(resultado.semestreMinimoPorDisciplina())
                .containsEntry(1L, 1)
                .containsEntry(2L, 1)
                .containsEntry(3L, 2)
                .containsEntry(4L, 3);
        assertThat(resultado.caminhoCriticoIds()).containsExactly(2L, 3L, 4L);
    }

    @Test
    void devePropagarErroQuandoGrafoTemCiclo() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Disciplina A", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Disciplina B", 2, 60));
        grafo.adicionarAresta(1L, 2L);
        grafo.adicionarAresta(2L, 1L);

        assertThatThrownBy(() -> calculator.calcular(grafo))
                .isInstanceOf(GrafoCiclicoException.class);
    }
}
