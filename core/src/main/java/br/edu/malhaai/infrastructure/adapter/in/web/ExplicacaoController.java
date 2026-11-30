package br.edu.malhaai.infrastructure.adapter.in.web;

import br.edu.malhaai.application.port.in.GerarExplicacaoUseCase;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.ExplicacaoResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.security.SecurityContextUsuarioProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/explicacao")
public class ExplicacaoController {

    private final GerarExplicacaoUseCase gerarExplicacaoUseCase;
    private final SecurityContextUsuarioProvider usuarioProvider;

    public ExplicacaoController(
            GerarExplicacaoUseCase gerarExplicacaoUseCase,
            SecurityContextUsuarioProvider usuarioProvider
    ) {
        this.gerarExplicacaoUseCase = gerarExplicacaoUseCase;
        this.usuarioProvider = usuarioProvider;
    }

    @GetMapping("/{disciplinaId}")
    public ExplicacaoResponse explicar(
            @PathVariable Long disciplinaId,
            @RequestParam(required = false) String semestre
    ) {
        String explicacao = gerarExplicacaoUseCase.executar(
                disciplinaId,
                Semestre.deOpcional(semestre),
                Optional.of(usuarioProvider.currentUserId())
        );
        return new ExplicacaoResponse(explicacao);
    }
}
