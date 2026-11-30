package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.AutenticarUsuarioUseCase.CadastroCommand;
import br.edu.malhaai.application.port.in.AutenticarUsuarioUseCase.LoginCommand;
import br.edu.malhaai.application.port.in.AutenticarUsuarioUseCase.ResultadoAutenticacao;
import br.edu.malhaai.application.port.out.PasswordHasherPort;
import br.edu.malhaai.application.port.out.TokenProviderPort;
import br.edu.malhaai.application.port.out.UsuarioRepositoryPort;
import br.edu.malhaai.domain.exception.AcessoNegadoException;
import br.edu.malhaai.domain.exception.CredenciaisInvalidasException;
import br.edu.malhaai.domain.exception.EmailJaCadastradoException;
import br.edu.malhaai.domain.model.Email;
import br.edu.malhaai.domain.model.Papel;
import br.edu.malhaai.domain.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutenticarUsuarioServiceTest {

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    @Mock
    private PasswordHasherPort passwordHasher;

    @Mock
    private TokenProviderPort tokenProvider;

    private AutenticarUsuarioService service;

    @BeforeEach
    void setUp() {
        when(passwordHasher.encode("timing-pad-not-a-real-account")).thenReturn("dummy-hash");
        service = new AutenticarUsuarioService(usuarioRepository, passwordHasher, tokenProvider);
    }

    @Test
    void deveBloquearCadastroPublicoDePapelPrivilegiado() {
        CadastroCommand cmd = new CadastroCommand(Email.de("coord@uni.edu"), "segredo123", Papel.COORDENACAO);

        assertThatThrownBy(() -> service.cadastrar(cmd))
                .isInstanceOf(AcessoNegadoException.class);
    }

    @Test
    void deveRejeitarCadastroComEmailDuplicado() {
        Email email = Email.de("aluno@uni.edu");
        when(usuarioRepository.existsByEmail(email)).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(new CadastroCommand(email, "segredo123", Papel.ALUNO)))
                .isInstanceOf(EmailJaCadastradoException.class);
    }

    @Test
    void deveCadastrarAlunoEGerarToken() {
        Email email = Email.de("Aluno@Uni.Edu");
        when(usuarioRepository.existsByEmail(email)).thenReturn(false);
        when(passwordHasher.encode("segredo123")).thenReturn("hashed");
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(tokenProvider.gerarToken(any())).thenReturn("jwt-token");

        ResultadoAutenticacao resultado = service.cadastrar(new CadastroCommand(email, "segredo123", Papel.ALUNO));

        assertThat(resultado.token()).isEqualTo("jwt-token");
        assertThat(resultado.email()).isEqualTo("aluno@uni.edu");
        assertThat(resultado.papel()).isEqualTo(Papel.ALUNO);
    }

    @Test
    void deveExecutarVerificacaoConstanteDeSenhaQuandoUsuarioNaoExiste() {
        Email email = Email.de("inexistente@uni.edu");
        when(usuarioRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(passwordHasher.matches("qualquer", "dummy-hash")).thenReturn(false);

        assertThatThrownBy(() -> service.autenticar(new LoginCommand(email, "qualquer")))
                .isInstanceOf(CredenciaisInvalidasException.class);
        verify(passwordHasher).matches("qualquer", "dummy-hash");
    }

    @Test
    void deveAutenticarUsuarioComSenhaValida() {
        Email email = Email.de("aluno@uni.edu");
        Usuario usuario = new Usuario(UUID.randomUUID(), email, "hashed", Papel.ALUNO);
        when(usuarioRepository.findByEmail(email)).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("segredo123", "hashed")).thenReturn(true);
        when(tokenProvider.gerarToken(usuario)).thenReturn("jwt-ok");

        ResultadoAutenticacao resultado = service.autenticar(new LoginCommand(email, "segredo123"));

        assertThat(resultado.token()).isEqualTo("jwt-ok");
        assertThat(resultado.usuarioId()).isEqualTo(usuario.id());
    }
}
