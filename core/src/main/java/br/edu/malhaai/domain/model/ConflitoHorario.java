package br.edu.malhaai.domain.model;

import java.util.Objects;

public record ConflitoHorario(
        Long id,
        Long disciplinaAId,
        Long disciplinaBId,
        Semestre semestre
) {

    public ConflitoHorario {
        Objects.requireNonNull(disciplinaAId, "disciplinaAId é obrigatório");
        Objects.requireNonNull(disciplinaBId, "disciplinaBId é obrigatório");
        Objects.requireNonNull(semestre, "semestre é obrigatório");
        if (disciplinaAId.equals(disciplinaBId)) {
            throw new IllegalArgumentException("Conflito de horário exige duas disciplinas distintas");
        }
    }

    public boolean envolveDisciplinaComOutro(Long disciplinaId, java.util.Set<Long> outras) {
        if (disciplinaId.equals(disciplinaAId) && outras.contains(disciplinaBId)) {
            return true;
        }
        return disciplinaId.equals(disciplinaBId) && outras.contains(disciplinaAId);
    }
}
