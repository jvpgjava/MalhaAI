package br.edu.malhaai.infrastructure.adapter.in.web;

import br.edu.malhaai.application.port.in.GerenciarProgressoUseCase;
import br.edu.malhaai.application.port.in.VerificarElegibilidadeReaUseCase;
import br.edu.malhaai.domain.model.AlunoProgresso;
import br.edu.malhaai.domain.model.ElegibilidadeRea;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.ElegibilidadeReaResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.ProgressoRequest;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.ProgressoResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.security.SecurityContextUsuarioProvider;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/aluno")
public class AlunoController {

    private final VerificarElegibilidadeReaUseCase verificarElegibilidadeReaUseCase;
    private final GerenciarProgressoUseCase gerenciarProgressoUseCase;
    private final SecurityContextUsuarioProvider usuarioProvider;

    public AlunoController(
            VerificarElegibilidadeReaUseCase verificarElegibilidadeReaUseCase,
            GerenciarProgressoUseCase gerenciarProgressoUseCase,
            SecurityContextUsuarioProvider usuarioProvider
    ) {
        this.verificarElegibilidadeReaUseCase = verificarElegibilidadeReaUseCase;
        this.gerenciarProgressoUseCase = gerenciarProgressoUseCase;
        this.usuarioProvider = usuarioProvider;
    }

    @GetMapping("/rea")
    public List<ElegibilidadeReaResponse> reaProprio(@RequestParam(required = false) String semestre) {
        UUID usuarioId = usuarioProvider.currentUserId();
        return mapRea(verificarElegibilidadeReaUseCase.executar(usuarioId, Semestre.deOpcional(semestre)));
    }

    @GetMapping("/{usuarioId}/rea")
    @PreAuthorize("hasAnyRole('COORDENACAO','DEV')")
    public List<ElegibilidadeReaResponse> reaDeAluno(
            @PathVariable UUID usuarioId,
            @RequestParam(required = false) String semestre
    ) {
        return mapRea(verificarElegibilidadeReaUseCase.executar(usuarioId, Semestre.deOpcional(semestre)));
    }

    @GetMapping("/progresso")
    public ProgressoResponse obterProgresso() {
        AlunoProgresso progresso = gerenciarProgressoUseCase.obter(usuarioProvider.currentUserId());
        return new ProgressoResponse(progresso.usuarioId(), progresso.disciplinasConcluidas());
    }

    @PutMapping("/progresso")
    public ProgressoResponse atualizarProgresso(@Valid @RequestBody ProgressoRequest request) {
        AlunoProgresso salvo = gerenciarProgressoUseCase.atualizar(
                usuarioProvider.currentUserId(),
                request.disciplinasConcluidas()
        );
        return new ProgressoResponse(salvo.usuarioId(), salvo.disciplinasConcluidas());
    }

    private static List<ElegibilidadeReaResponse> mapRea(List<ElegibilidadeRea> lista) {
        return lista.stream()
                .map(e -> new ElegibilidadeReaResponse(e.disciplinaId(), e.motivo()))
                .toList();
    }
}
