package br.edu.malhaai.domain.exception;

public final class EmailJaCadastradoException extends DomainException {

    public EmailJaCadastradoException() {
        super("Não foi possível concluir o cadastro com este e-mail");
    }
}
