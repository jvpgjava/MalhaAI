package br.edu.malhaai.domain.model;

import java.util.Objects;

public record ElegibilidadeRea(
        Long disciplinaId,
        MotivoRea motivo
) {

    public ElegibilidadeRea {
        Objects.requireNonNull(disciplinaId, "disciplinaId é obrigatório");
        Objects.requireNonNull(motivo, "motivo é obrigatório");
    }
}
