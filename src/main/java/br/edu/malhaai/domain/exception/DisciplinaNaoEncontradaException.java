package br.edu.malhaai.domain.exception;

public final class DisciplinaNaoEncontradaException extends DomainException {

    private final Long disciplinaId;

    public DisciplinaNaoEncontradaException(Long disciplinaId) {
        super("Disciplina não encontrada: " + disciplinaId);
        this.disciplinaId = disciplinaId;
    }

    public Long getDisciplinaId() {
        return disciplinaId;
    }
}
