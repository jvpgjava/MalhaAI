package br.edu.malhaai.domain.exception;

import java.util.UUID;

public final class UsuarioNaoEncontradoException extends DomainException {

    public UsuarioNaoEncontradoException(UUID usuarioId) {
        super("Usuário não encontrado: " + usuarioId);
    }

    public UsuarioNaoEncontradoException(String message) {
        super(message);
    }
}
