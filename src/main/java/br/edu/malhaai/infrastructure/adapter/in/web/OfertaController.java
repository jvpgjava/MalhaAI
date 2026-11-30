package br.edu.malhaai.infrastructure.adapter.in.web;

import br.edu.malhaai.application.port.in.GerenciarOfertaUseCase;
import br.edu.malhaai.application.port.in.GerenciarOfertaUseCase.SalvarOfertaCommand;
import br.edu.malhaai.domain.model.OfertaSemestral;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.OfertaRequest;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.OfertaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/oferta")
public class OfertaController {

    private final GerenciarOfertaUseCase gerenciarOfertaUseCase;

    public OfertaController(GerenciarOfertaUseCase gerenciarOfertaUseCase) {
        this.gerenciarOfertaUseCase = gerenciarOfertaUseCase;
    }

    @GetMapping
    public List<OfertaResponse> listar(@RequestParam String semestre) {
        return gerenciarOfertaUseCase.listarPorSemestre(Semestre.de(semestre)).stream()
                .map(OfertaController::toResponse)
                .toList();
    }

    @GetMapping("/semestres")
    public List<String> semestres() {
        return gerenciarOfertaUseCase.listarSemestresDisponiveis();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('COORDENACAO','DEV')")
    public OfertaResponse salvar(@Valid @RequestBody OfertaRequest request) {
        OfertaSemestral salva = gerenciarOfertaUseCase.salvarOferta(new SalvarOfertaCommand(
                request.disciplinaId(),
                Semestre.de(request.semestre()),
                request.vagas(),
                request.ofertada()
        ));
        return toResponse(salva);
    }

    private static OfertaResponse toResponse(OfertaSemestral oferta) {
        return new OfertaResponse(
                oferta.id(),
                oferta.disciplinaId(),
                oferta.semestre().valor(),
                oferta.vagas(),
                oferta.ofertada()
        );
    }
}
