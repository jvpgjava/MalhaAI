package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.out.AlunoProgressoRepositoryPort;
import br.edu.malhaai.application.port.out.ConflitoHorarioRepositoryPort;
import br.edu.malhaai.application.port.out.DisciplinaRepositoryPort;
import br.edu.malhaai.application.port.out.OfertaSemestralRepositoryPort;
import br.edu.malhaai.domain.model.AlunoProgresso;
import br.edu.malhaai.domain.model.ConflitoHorario;
import br.edu.malhaai.domain.model.ElegibilidadeRea;
import br.edu.malhaai.domain.model.MotivoRea;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.domain.policy.RegraElegibilidadeRea;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificarElegibilidadeReaServiceTest {

    @Mock
    private DisciplinaRepositoryPort disciplinaRepository;

    @Mock
    private AlunoProgressoRepositoryPort progressoRepository;

    @Mock
    private OfertaSemestralRepositoryPort ofertaRepository;

    @Mock
    private ConflitoHorarioRepositoryPort conflitoRepository;

    @Test
    void deveCombinarOfertaEConflitosDoSemestreNaRegraRea() {
        UUID alunoId = UUID.randomUUID();
        Semestre semestre = Semestre.de("2026.1");

        when(disciplinaRepository.findAllIds()).thenReturn(Set.of(1L, 2L, 3L, 4L));
        when(progressoRepository.findByUsuarioId(alunoId))
                .thenReturn(Optional.of(new AlunoProgresso(alunoId, Set.of(1L, 2L))));
        when(ofertaRepository.findDisciplinaIdsOfertadas(Optional.of(semestre)))
                .thenReturn(Set.of(1L, 2L, 3L, 4L));
        when(conflitoRepository.findBySemestre(semestre))
                .thenReturn(List.of(new ConflitoHorario(1L, 3L, 4L, semestre)));

        VerificarElegibilidadeReaService service = new VerificarElegibilidadeReaService(
                disciplinaRepository,
                progressoRepository,
                ofertaRepository,
                conflitoRepository,
                new RegraElegibilidadeRea()
        );

        List<ElegibilidadeRea> resultado = service.executar(alunoId, Optional.of(semestre));

        assertThat(resultado).containsExactlyInAnyOrder(
                new ElegibilidadeRea(3L, MotivoRea.CONFLITO_HORARIO),
                new ElegibilidadeRea(4L, MotivoRea.CONFLITO_HORARIO)
        );
    }
}
