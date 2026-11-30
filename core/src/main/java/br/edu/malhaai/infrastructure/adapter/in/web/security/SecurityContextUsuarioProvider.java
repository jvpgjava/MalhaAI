package br.edu.malhaai.infrastructure.adapter.in.web.security;

import br.edu.malhaai.domain.exception.AcessoNegadoException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SecurityContextUsuarioProvider {

    public UUID currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UsuarioPrincipal principal)) {
            throw new AcessoNegadoException("Usuário não autenticado");
        }
        return principal.usuarioId();
    }
}
