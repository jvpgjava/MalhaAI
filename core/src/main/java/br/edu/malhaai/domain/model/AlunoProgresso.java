package br.edu.malhaai.domain.model;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record AlunoProgresso(
        UUID usuarioId,
        Set<Long> disciplinasConcluidas
) {

    public AlunoProgresso {
        Objects.requireNonNull(usuarioId, "usuarioId é obrigatório");
        disciplinasConcluidas = disciplinasConcluidas == null
                ? Set.of()
                : Set.copyOf(disciplinasConcluidas);
    }

    public static AlunoProgresso vazio(UUID usuarioId) {
        return new AlunoProgresso(usuarioId, Set.of());
    }
}
