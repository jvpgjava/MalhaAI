package br.edu.malhaai.infrastructure.adapter.in.web;

import br.edu.malhaai.application.port.in.GerenciarMatrizUseCase;
import br.edu.malhaai.application.port.in.GerenciarMatrizUseCase.CriarDisciplinaCommand;
import br.edu.malhaai.application.port.in.GerenciarMatrizUseCase.CriarPreRequisitoCommand;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.PreRequisito;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.DisciplinaRequest;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.DisciplinaResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.PreRequisitoRequest;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.PreRequisitoResponse;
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
@RequestMapping("/api")
public class DisciplinaController {

    private final GerenciarMatrizUseCase gerenciarMatrizUseCase;

    public DisciplinaController(GerenciarMatrizUseCase gerenciarMatrizUseCase) {
        this.gerenciarMatrizUseCase = gerenciarMatrizUseCase;
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> listar() {
        return gerenciarMatrizUseCase.listarDisciplinas().stream()
                .map(DisciplinaController::toResponse)
                .toList();
    }

    @PostMapping("/disciplinas")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('COORDENACAO','DEV')")
    public DisciplinaResponse criar(@Valid @RequestBody DisciplinaRequest request) {
        Disciplina salva = gerenciarMatrizUseCase.criarDisciplina(
                new CriarDisciplinaCommand(request.nome(), request.semestreSugerido(), request.cargaHoraria())
        );
        return toResponse(salva);
    }

    @PostMapping("/pre-requisitos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('COORDENACAO','DEV')")
    public PreRequisitoResponse criarPreRequisito(@Valid @RequestBody PreRequisitoRequest request) {
        PreRequisito salvo = gerenciarMatrizUseCase.criarPreRequisito(
                new CriarPreRequisitoCommand(request.disciplinaId(), request.preRequisitoId())
        );
        return new PreRequisitoResponse(salvo.id(), salvo.disciplinaId(), salvo.preRequisitoId());
    }

    private static DisciplinaResponse toResponse(Disciplina disciplina) {
        return new DisciplinaResponse(
                disciplina.id(),
                disciplina.nome(),
                disciplina.semestreSugerido(),
                disciplina.cargaHoraria()
        );
    }
}
