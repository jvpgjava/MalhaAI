package br.edu.malhaai.domain.exception;

public sealed abstract class DomainException extends RuntimeException
        permits AcessoNegadoException,
                CredenciaisInvalidasException,
                DisciplinaNaoEncontradaException,
                EmailJaCadastradoException,
                GrafoCiclicoException,
                LlmIndisponivelException,
                PreRequisitoInvalidoException,
                SemestreInvalidoException,
                UsuarioNaoEncontradoException {

    protected DomainException(String message) {
        super(message);
    }

    protected DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
