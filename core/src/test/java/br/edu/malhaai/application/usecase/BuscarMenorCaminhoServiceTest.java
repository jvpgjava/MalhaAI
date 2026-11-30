package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.ObterGrafoUseCase;
import br.edu.malhaai.application.port.out.AlunoProgressoRepositoryPort;
import br.edu.malhaai.domain.exception.DisciplinaNaoEncontradaException;
import br.edu.malhaai.domain.model.AlunoProgresso;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.GrafoCurricular;
import br.edu.malhaai.domain.service.DijkstraMenorCaminho;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuscarMenorCaminhoServiceTest {

    @Mock
    private ObterGrafoUseCase obterGrafoUseCase;

    @Mock
    private AlunoProgressoRepositoryPort progressoRepository;

    @Test
    void deveExcluirDisciplinasJaConcluidasDoCaminhoRetornado() {
        GrafoCurricular grafo = montarGrafoLinear();
        UUID alunoId = UUID.randomUUID();

        when(obterGrafoUseCase.executar(Optional.empty())).thenReturn(grafo);
        when(progressoRepository.findByUsuarioId(alunoId))
                .thenReturn(Optional.of(new AlunoProgresso(alunoId, Set.of(1L))));

        BuscarMenorCaminhoService service = new BuscarMenorCaminhoService(
                obterGrafoUseCase,
                new DijkstraMenorCaminho(),
                progressoRepository
        );

        List<Long> caminho = service.executar(3L, Optional.empty(), alunoId, Optional.empty());

        assertThat(caminho).containsExactly(2L, 3L);
    }

    @Test
    void deveUsarOrigemExplicitaSemConsultarProgresso() {
        GrafoCurricular grafo = montarGrafoLinear();
        when(obterGrafoUseCase.executar(Optional.empty())).thenReturn(grafo);

        BuscarMenorCaminhoService service = new BuscarMenorCaminhoService(
                obterGrafoUseCase,
                new DijkstraMenorCaminho(),
                progressoRepository
        );

        List<Long> caminho = service.executar(3L, Optional.of(1L), UUID.randomUUID(), Optional.empty());

        assertThat(caminho).containsExactly(1L, 2L, 3L);
    }

    @Test
    void deveLancarExcecaoQuandoDestinoNaoExisteNoGrafo() {
        when(obterGrafoUseCase.executar(Optional.empty())).thenReturn(montarGrafoLinear());

        BuscarMenorCaminhoService service = new BuscarMenorCaminhoService(
                obterGrafoUseCase,
                new DijkstraMenorCaminho(),
                progressoRepository
        );

        assertThatThrownBy(() -> service.executar(99L, Optional.empty(), UUID.randomUUID(), Optional.empty()))
                .isInstanceOf(DisciplinaNaoEncontradaException.class);
    }

    private static GrafoCurricular montarGrafoLinear() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Introdução", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Programação I", 2, 90));
        grafo.adicionarDisciplina(new Disciplina(3L, "Estruturas de Dados", 3, 90));
        grafo.adicionarAresta(1L, 2L);
        grafo.adicionarAresta(2L, 3L);
        return grafo;
    }
}
