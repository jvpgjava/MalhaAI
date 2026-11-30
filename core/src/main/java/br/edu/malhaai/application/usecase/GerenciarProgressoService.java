package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.GerenciarProgressoUseCase;
import br.edu.malhaai.application.port.out.AlunoProgressoRepositoryPort;
import br.edu.malhaai.application.port.out.DisciplinaRepositoryPort;
import br.edu.malhaai.domain.exception.DisciplinaNaoEncontradaException;
import br.edu.malhaai.domain.model.AlunoProgresso;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class GerenciarProgressoService implements GerenciarProgressoUseCase {

    private final AlunoProgressoRepositoryPort progressoRepository;
    private final DisciplinaRepositoryPort disciplinaRepository;

    public GerenciarProgressoService(
            AlunoProgressoRepositoryPort progressoRepository,
            DisciplinaRepositoryPort disciplinaRepository
    ) {
        this.progressoRepository = Objects.requireNonNull(progressoRepository);
        this.disciplinaRepository = Objects.requireNonNull(disciplinaRepository);
    }

    @Override
    public AlunoProgresso obter(UUID usuarioId) {
        Objects.requireNonNull(usuarioId, "usuarioId é obrigatório");
        return progressoRepository.findByUsuarioId(usuarioId)
                .orElseGet(() -> AlunoProgresso.vazio(usuarioId));
    }

    @Override
    public AlunoProgresso atualizar(UUID usuarioId, Set<Long> disciplinasConcluidas) {
        Objects.requireNonNull(usuarioId, "usuarioId é obrigatório");
        Set<Long> concluidas = disciplinasConcluidas == null ? Set.of() : Set.copyOf(disciplinasConcluidas);
        if (!concluidas.isEmpty()) {
            Set<Long> existentes = disciplinaRepository.findAllIds();
            for (Long id : concluidas) {
                if (!existentes.contains(id)) {
                    throw new DisciplinaNaoEncontradaException(id);
                }
            }
        }
        return progressoRepository.save(new AlunoProgresso(usuarioId, concluidas));
    }
}
