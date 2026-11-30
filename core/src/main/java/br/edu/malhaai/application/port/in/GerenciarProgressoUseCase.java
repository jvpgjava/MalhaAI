package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.AlunoProgresso;

import java.util.Set;
import java.util.UUID;

public interface GerenciarProgressoUseCase {

    AlunoProgresso obter(UUID usuarioId);

    AlunoProgresso atualizar(UUID usuarioId, Set<Long> disciplinasConcluidas);
}
