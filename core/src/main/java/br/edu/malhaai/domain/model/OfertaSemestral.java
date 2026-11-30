package br.edu.malhaai.domain.model;

import java.util.Objects;

public record OfertaSemestral(
        Long id,
        Long disciplinaId,
        Semestre semestre,
        int vagas,
        boolean ofertada
) {

    public OfertaSemestral {
        Objects.requireNonNull(disciplinaId, "disciplinaId é obrigatório");
        Objects.requireNonNull(semestre, "semestre é obrigatório");
        if (vagas < 0 || vagas > 10_000) {
            throw new IllegalArgumentException("Vagas devem estar entre 0 e 10000");
        }
    }

    public static OfertaSemestral nova(Long disciplinaId, Semestre semestre, int vagas, boolean ofertada) {
        return new OfertaSemestral(null, disciplinaId, semestre, vagas, ofertada);
    }
}
