package br.edu.malhaai.infrastructure.adapter.in.web;

import br.edu.malhaai.application.port.in.GerenciarUsuariosAdminUseCase;
import br.edu.malhaai.application.port.in.GerenciarUsuariosAdminUseCase.CriarUsuarioAdminCommand;
import br.edu.malhaai.application.port.in.GerenciarUsuariosAdminUseCase.UsuarioResumo;
import br.edu.malhaai.domain.model.Email;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.AuthDtos.AdminCriarUsuarioRequest;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.AuthDtos.AdminUsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('DEV')")
public class AdminController {

    private final GerenciarUsuariosAdminUseCase gerenciarUsuariosAdminUseCase;

    public AdminController(GerenciarUsuariosAdminUseCase gerenciarUsuariosAdminUseCase) {
        this.gerenciarUsuariosAdminUseCase = gerenciarUsuariosAdminUseCase;
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminUsuarioResponse criarUsuario(@Valid @RequestBody AdminCriarUsuarioRequest request) {
        UsuarioResumo salvo = gerenciarUsuariosAdminUseCase.criarUsuario(
                new CriarUsuarioAdminCommand(Email.de(request.email()), request.senha(), request.papel())
        );
        return new AdminUsuarioResponse(salvo.usuarioId(), salvo.email(), salvo.papel());
    }

    @GetMapping("/usuarios")
    public List<AdminUsuarioResponse> listarUsuarios() {
        return gerenciarUsuariosAdminUseCase.listarUsuarios().stream()
                .map(u -> new AdminUsuarioResponse(u.usuarioId(), u.email(), u.papel()))
                .toList();
    }
}
