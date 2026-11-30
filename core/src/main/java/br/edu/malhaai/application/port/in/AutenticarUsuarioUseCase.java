package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.Email;
import br.edu.malhaai.domain.model.Papel;

import java.util.UUID;

public interface AutenticarUsuarioUseCase {

    record CadastroCommand(Email email, String senha, Papel papel) {
    }

    record LoginCommand(Email email, String senha) {
    }

    record ResultadoAutenticacao(String token, UUID usuarioId, String email, Papel papel) {
    }

    ResultadoAutenticacao cadastrar(CadastroCommand command);

    ResultadoAutenticacao autenticar(LoginCommand command);
}
