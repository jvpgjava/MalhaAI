package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.Email;
import br.edu.malhaai.domain.model.Papel;

import java.util.List;
import java.util.UUID;

public interface GerenciarUsuariosAdminUseCase {

    record CriarUsuarioAdminCommand(Email email, String senha, Papel papel) {
    }

    record UsuarioResumo(UUID usuarioId, String email, Papel papel) {
    }

    UsuarioResumo criarUsuario(CriarUsuarioAdminCommand command);

    List<UsuarioResumo> listarUsuarios();
}
