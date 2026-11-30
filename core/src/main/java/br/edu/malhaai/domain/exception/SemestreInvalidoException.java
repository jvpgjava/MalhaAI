package br.edu.malhaai.domain.exception;

public final class SemestreInvalidoException extends DomainException {

    public SemestreInvalidoException(String valorBruto) {
        super("Semestre inválido: '" + valorBruto + "'. Use o formato YYYY.1 ou YYYY.2 (ex.: 2026.1)");
    }
}
