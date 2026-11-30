package br.edu.malhaai.domain.model;

import br.edu.malhaai.domain.exception.PreRequisitoInvalidoException;

import java.util.Objects;

public record PreRequisito(
        Long id,
        Long disciplinaId,
        Long preRequisitoId
) {

    public PreRequisito {
        Objects.requireNonNull(disciplinaId, "disciplinaId é obrigatório");
        Objects.requireNonNull(preRequisitoId, "preRequisitoId é obrigatório");
        if (disciplinaId.equals(preRequisitoId)) {
            throw new PreRequisitoInvalidoException("Uma disciplina não pode ser pré-requisito de si mesma");
        }
    }

    public static PreRequisito novo(Long disciplinaId, Long preRequisitoId) {
        return new PreRequisito(null, disciplinaId, preRequisitoId);
    }
}
