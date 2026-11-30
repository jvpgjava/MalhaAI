package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.AutenticarUsuarioUseCase;
import br.edu.malhaai.application.port.out.PasswordHasherPort;
import br.edu.malhaai.application.port.out.TokenProviderPort;
import br.edu.malhaai.application.port.out.UsuarioRepositoryPort;
import br.edu.malhaai.domain.exception.AcessoNegadoException;
import br.edu.malhaai.domain.exception.CredenciaisInvalidasException;
import br.edu.malhaai.domain.exception.EmailJaCadastradoException;
import br.edu.malhaai.domain.model.Papel;
import br.edu.malhaai.domain.model.Usuario;

import java.util.Objects;
import java.util.Optional;

public final class AutenticarUsuarioService implements AutenticarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepository;
    private final PasswordHasherPort passwordHasher;
    private final TokenProviderPort tokenProvider;
    private final String dummyHash;

    public AutenticarUsuarioService(
            UsuarioRepositoryPort usuarioRepository,
            PasswordHasherPort passwordHasher,
            TokenProviderPort tokenProvider
    ) {
        this.usuarioRepository = Objects.requireNonNull(usuarioRepository);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.tokenProvider = Objects.requireNonNull(tokenProvider);
        this.dummyHash = passwordHasher.encode("timing-pad-not-a-real-account");
    }

    @Override
    public ResultadoAutenticacao cadastrar(CadastroCommand command) {
        Objects.requireNonNull(command, "command é obrigatório");
        if (command.papel() != Papel.ALUNO) {
            throw new AcessoNegadoException("Cadastro público permitido apenas para o papel ALUNO");
        }
        if (usuarioRepository.existsByEmail(command.email())) {
            throw new EmailJaCadastradoException();
        }
        Usuario novo = Usuario.novo(
                command.email(),
                passwordHasher.encode(command.senha()),
                Papel.ALUNO
        );
        Usuario salvo = usuarioRepository.save(novo);
        String token = tokenProvider.gerarToken(salvo);
        return new ResultadoAutenticacao(token, salvo.id(), salvo.email().valor(), salvo.papel());
    }

    @Override
    public ResultadoAutenticacao autenticar(LoginCommand command) {
        Objects.requireNonNull(command, "command é obrigatório");
        Optional<Usuario> encontrado = usuarioRepository.findByEmail(command.email());
        String hash = encontrado.map(Usuario::senhaHash).orElse(dummyHash);
        boolean senhaValida = passwordHasher.matches(command.senha(), hash);
        if (encontrado.isEmpty() || !senhaValida) {
            throw new CredenciaisInvalidasException();
        }
        Usuario usuario = encontrado.get();
        String token = tokenProvider.gerarToken(usuario);
        return new ResultadoAutenticacao(token, usuario.id(), usuario.email().valor(), usuario.papel());
    }
}
