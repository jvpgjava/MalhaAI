package br.edu.malhaai.infrastructure.adapter.in.web;

import br.edu.malhaai.application.port.in.AutenticarUsuarioUseCase;
import br.edu.malhaai.application.port.in.AutenticarUsuarioUseCase.CadastroCommand;
import br.edu.malhaai.application.port.in.AutenticarUsuarioUseCase.LoginCommand;
import br.edu.malhaai.application.port.in.AutenticarUsuarioUseCase.ResultadoAutenticacao;
import br.edu.malhaai.domain.model.Email;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.AuthDtos.AuthResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.AuthDtos.CadastroRequest;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.AuthDtos.LoginRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AutenticarUsuarioUseCase autenticarUsuarioUseCase;

    public AuthController(AutenticarUsuarioUseCase autenticarUsuarioUseCase) {
        this.autenticarUsuarioUseCase = autenticarUsuarioUseCase;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse cadastro(@Valid @RequestBody CadastroRequest request) {
        ResultadoAutenticacao resultado = autenticarUsuarioUseCase.cadastrar(
                new CadastroCommand(Email.de(request.email()), request.senha(), request.papel())
        );
        return toResponse(resultado);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        ResultadoAutenticacao resultado = autenticarUsuarioUseCase.autenticar(
                new LoginCommand(Email.de(request.email()), request.senha())
        );
        return toResponse(resultado);
    }

    private static AuthResponse toResponse(ResultadoAutenticacao resultado) {
        return new AuthResponse(
                resultado.token(),
                resultado.usuarioId(),
                resultado.email(),
                resultado.papel()
        );
    }
}
