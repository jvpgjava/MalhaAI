package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.GerenciarUsuariosAdminUseCase;
import br.edu.malhaai.application.port.out.PasswordHasherPort;
import br.edu.malhaai.application.port.out.UsuarioRepositoryPort;
import br.edu.malhaai.domain.exception.EmailJaCadastradoException;
import br.edu.malhaai.domain.model.Usuario;

import java.util.List;
import java.util.Objects;

public final class GerenciarUsuariosAdminService implements GerenciarUsuariosAdminUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final PasswordHasherPort passwordHasher;

    public GerenciarUsuariosAdminService(
            UsuarioRepositoryPort usuarioRepository,
            PasswordHasherPort passwordHasher
    ) {
        this.usuarioRepository = Objects.requireNonNull(usuarioRepository);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
    }

    @Override
    public UsuarioResumo criarUsuario(CriarUsuarioAdminCommand command) {
        Objects.requireNonNull(command, "command é obrigatório");
        if (usuarioRepository.existsByEmail(command.email())) {
            throw new EmailJaCadastradoException();
        }
        Usuario novo = Usuario.novo(
                command.email(),
                passwordHasher.encode(command.senha()),
                command.papel()
        );
        Usuario salvo = usuarioRepository.save(novo);
        return new UsuarioResumo(salvo.id(), salvo.email().valor(), salvo.papel());
    }

    @Override
    public List<UsuarioResumo> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(u -> new UsuarioResumo(u.id(), u.email().valor(), u.papel()))
                .toList();
    }
}
