package br.edu.malhaai.application.port.out;

import br.edu.malhaai.domain.model.AlunoProgresso;

import java.util.Optional;
import java.util.UUID;

public interface AlunoProgressoRepositoryPort {

    Optional<AlunoProgresso> findByUsuarioId(UUID usuarioId);

    AlunoProgresso save(AlunoProgresso progresso);
}
