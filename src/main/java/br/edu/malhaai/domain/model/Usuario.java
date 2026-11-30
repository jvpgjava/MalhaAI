package br.edu.malhaai.domain.model;

import java.util.Objects;
import java.util.UUID;

public record Usuario(
        UUID id,
        Email email,
        String senhaHash,
        Papel papel
) {

    public Usuario {
        Objects.requireNonNull(id, "id é obrigatório");
        Objects.requireNonNull(email, "email é obrigatório");
        if (senhaHash == null || senhaHash.isBlank()) {
            throw new IllegalArgumentException("senhaHash é obrigatório");
        }
        Objects.requireNonNull(papel, "papel é obrigatório");
    }

    public static Usuario novo(Email email, String senhaHash, Papel papel) {
        return new Usuario(UUID.randomUUID(), email, senhaHash, papel);
    }
}
