package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.out.AlunoProgressoRepositoryPort;
import br.edu.malhaai.application.port.out.DisciplinaRepositoryPort;
import br.edu.malhaai.domain.exception.DisciplinaNaoEncontradaException;
import br.edu.malhaai.domain.model.AlunoProgresso;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GerenciarProgressoServiceTest {

    @Mock
    private AlunoProgressoRepositoryPort progressoRepository;

    @Mock
    private DisciplinaRepositoryPort disciplinaRepository;

    @Test
    void deveRejeitarAtualizacaoComDisciplinaInexistente() {
        when(disciplinaRepository.findAllIds()).thenReturn(Set.of(1L, 2L));

        GerenciarProgressoService service = new GerenciarProgressoService(progressoRepository, disciplinaRepository);

        assertThatThrownBy(() -> service.atualizar(UUID.randomUUID(), Set.of(1L, 99L)))
                .isInstanceOf(DisciplinaNaoEncontradaException.class);
    }

    @Test
    void deveAtualizarProgressoQuandoTodasDisciplinasExistem() {
        UUID alunoId = UUID.randomUUID();
        when(disciplinaRepository.findAllIds()).thenReturn(Set.of(1L, 2L, 3L));
        when(progressoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        GerenciarProgressoService service = new GerenciarProgressoService(progressoRepository, disciplinaRepository);
        AlunoProgresso salvo = service.atualizar(alunoId, Set.of(1L, 2L));

        assertThat(salvo.usuarioId()).isEqualTo(alunoId);
        assertThat(salvo.disciplinasConcluidas()).containsExactlyInAnyOrder(1L, 2L);
    }
}
