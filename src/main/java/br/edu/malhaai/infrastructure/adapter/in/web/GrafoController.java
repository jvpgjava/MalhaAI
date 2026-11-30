package br.edu.malhaai.infrastructure.adapter.in.web;

import br.edu.malhaai.application.port.in.BuscarMenorCaminhoUseCase;
import br.edu.malhaai.application.port.in.CalcularCaminhoCriticoUseCase;
import br.edu.malhaai.application.port.in.ObterGrafoUseCase;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.GrafoCurricular;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.domain.service.CaminhoCriticoResultado;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.ArestaResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.CaminhoCriticoResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.CaminhoResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.DisciplinaResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.GrafoResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.security.SecurityContextUsuarioProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/grafo")
public class GrafoController {

    private final ObterGrafoUseCase obterGrafoUseCase;
    private final CalcularCaminhoCriticoUseCase calcularCaminhoCriticoUseCase;
    private final BuscarMenorCaminhoUseCase buscarMenorCaminhoUseCase;
    private final SecurityContextUsuarioProvider usuarioProvider;

    public GrafoController(
            ObterGrafoUseCase obterGrafoUseCase,
            CalcularCaminhoCriticoUseCase calcularCaminhoCriticoUseCase,
            BuscarMenorCaminhoUseCase buscarMenorCaminhoUseCase,
            SecurityContextUsuarioProvider usuarioProvider
    ) {
        this.obterGrafoUseCase = obterGrafoUseCase;
        this.calcularCaminhoCriticoUseCase = calcularCaminhoCriticoUseCase;
        this.buscarMenorCaminhoUseCase = buscarMenorCaminhoUseCase;
        this.usuarioProvider = usuarioProvider;
    }

    @GetMapping
    public GrafoResponse grafo(@RequestParam(required = false) String semestre) {
        GrafoCurricular grafo = obterGrafoUseCase.executar(Semestre.deOpcional(semestre));
        List<DisciplinaResponse> disciplinas = grafo.getNos().values().stream()
                .map(GrafoController::toDisciplinaResponse)
                .toList();
        List<ArestaResponse> arestas = new ArrayList<>();
        grafo.getAdjacencia().forEach((preReqId, dependentes) -> {
            for (Long disciplinaId : dependentes) {
                arestas.add(new ArestaResponse(preReqId, disciplinaId));
            }
        });
        return new GrafoResponse(disciplinas, arestas);
    }

    @GetMapping("/caminho-critico")
    public CaminhoCriticoResponse caminhoCritico(
            @RequestParam(required = false) String semestre,
            @RequestParam(defaultValue = "true") boolean considerarProgresso
    ) {
        Optional<UUID> usuarioId = considerarProgresso
                ? Optional.of(usuarioProvider.currentUserId())
                : Optional.empty();
        CaminhoCriticoResultado resultado = calcularCaminhoCriticoUseCase.executar(
                Semestre.deOpcional(semestre),
                usuarioId
        );
        return new CaminhoCriticoResponse(
                resultado.semestreMinimoPorDisciplina(),
                resultado.totalSemestres(),
                resultado.caminhoCriticoIds()
        );
    }

    @GetMapping("/caminho")
    public CaminhoResponse caminho(
            @RequestParam Long destino,
            @RequestParam(required = false) Long origem,
            @RequestParam(required = false) String semestre
    ) {
        List<Long> rota = buscarMenorCaminhoUseCase.executar(
                destino,
                Optional.ofNullable(origem),
                usuarioProvider.currentUserId(),
                Semestre.deOpcional(semestre)
        );
        return new CaminhoResponse(rota);
    }

    private static DisciplinaResponse toDisciplinaResponse(Disciplina disciplina) {
        return new DisciplinaResponse(
                disciplina.id(),
                disciplina.nome(),
                disciplina.semestreSugerido(),
                disciplina.cargaHoraria()
        );
    }
}
