package br.edu.malhaai.domain.exception;

public final class LlmIndisponivelException extends DomainException {

    public LlmIndisponivelException(String message) {
        super(message);
    }

    public LlmIndisponivelException(String message, Throwable cause) {
        super(message, cause);
    }
}
