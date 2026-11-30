package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.ObterGrafoUseCase;
import br.edu.malhaai.application.port.out.AlunoProgressoRepositoryPort;
import br.edu.malhaai.domain.model.AlunoProgresso;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.GrafoCurricular;
import br.edu.malhaai.domain.service.CaminhoCriticoDpCalculator;
import br.edu.malhaai.domain.service.CaminhoCriticoResultado;
import br.edu.malhaai.domain.service.KahnOrdenacaoTopologica;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalcularCaminhoCriticoServiceTest {

    @Mock
    private ObterGrafoUseCase obterGrafoUseCase;

    @Mock
    private AlunoProgressoRepositoryPort progressoRepository;

    @Test
    void deveRemoverDisciplinasConcluidasAntesDeCalcularCaminhoCritico() {
        GrafoCurricular grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Introdução", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Programação I", 2, 90));
        grafo.adicionarDisciplina(new Disciplina(3L, "Estruturas de Dados", 3, 90));
        grafo.adicionarAresta(1L, 2L);
        grafo.adicionarAresta(2L, 3L);

        UUID alunoId = UUID.randomUUID();
        when(obterGrafoUseCase.executar(Optional.empty())).thenReturn(grafo);
        when(progressoRepository.findByUsuarioId(alunoId))
                .thenReturn(Optional.of(new AlunoProgresso(alunoId, Set.of(1L))));

        CalcularCaminhoCriticoService service = new CalcularCaminhoCriticoService(
                obterGrafoUseCase,
                new CaminhoCriticoDpCalculator(new KahnOrdenacaoTopologica()),
                progressoRepository
        );

        CaminhoCriticoResultado resultado = service.executar(Optional.empty(), Optional.of(alunoId));

        assertThat(resultado.totalSemestres()).isEqualTo(2);
        assertThat(resultado.caminhoCriticoIds()).containsExactly(2L, 3L);
    }
}
