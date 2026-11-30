package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.GerenciarMatrizUseCase.CriarPreRequisitoCommand;
import br.edu.malhaai.application.port.in.ObterGrafoUseCase;
import br.edu.malhaai.application.port.out.DisciplinaRepositoryPort;
import br.edu.malhaai.application.port.out.PreRequisitoRepositoryPort;
import br.edu.malhaai.domain.exception.GrafoCiclicoException;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.GrafoCurricular;
import br.edu.malhaai.domain.model.PreRequisito;
import br.edu.malhaai.domain.service.KahnOrdenacaoTopologica;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GerenciarMatrizServiceTest {

    @Mock
    private DisciplinaRepositoryPort disciplinaRepository;

    @Mock
    private PreRequisitoRepositoryPort preRequisitoRepository;

    @Mock
    private ObterGrafoUseCase obterGrafoUseCase;

    @Test
    void deveImpedirCadastroDePreRequisitoQueCriaCiclo() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Introdução", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Programação I", 2, 90));
        grafo.adicionarAresta(1L, 2L);

        when(disciplinaRepository.existsById(1L)).thenReturn(true);
        when(disciplinaRepository.existsById(2L)).thenReturn(true);
        when(preRequisitoRepository.existsByDisciplinaIdAndPreRequisitoId(1L, 2L)).thenReturn(false);
        when(obterGrafoUseCase.executar(Optional.empty())).thenReturn(grafo);

        GerenciarMatrizService service = new GerenciarMatrizService(
                disciplinaRepository,
                preRequisitoRepository,
                obterGrafoUseCase,
                new KahnOrdenacaoTopologica()
        );

        assertThatThrownBy(() -> service.criarPreRequisito(new CriarPreRequisitoCommand(1L, 2L)))
                .isInstanceOf(GrafoCiclicoException.class);
        verify(preRequisitoRepository, never()).save(any());
    }

    @Test
    void deveSalvarPreRequisitoValidoSemCiclo() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Introdução", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Programação I", 2, 90));

        when(disciplinaRepository.existsById(1L)).thenReturn(true);
        when(disciplinaRepository.existsById(2L)).thenReturn(true);
        when(preRequisitoRepository.existsByDisciplinaIdAndPreRequisitoId(2L, 1L)).thenReturn(false);
        when(obterGrafoUseCase.executar(Optional.empty())).thenReturn(grafo);
        when(preRequisitoRepository.save(any())).thenReturn(new PreRequisito(10L, 2L, 1L));

        GerenciarMatrizService service = new GerenciarMatrizService(
                disciplinaRepository,
                preRequisitoRepository,
                obterGrafoUseCase,
                new KahnOrdenacaoTopologica()
        );

        PreRequisito salvo = service.criarPreRequisito(new CriarPreRequisitoCommand(2L, 1L));

        assertThat(salvo.id()).isEqualTo(10L);
        assertThat(salvo.disciplinaId()).isEqualTo(2L);
        assertThat(salvo.preRequisitoId()).isEqualTo(1L);
    }
}
