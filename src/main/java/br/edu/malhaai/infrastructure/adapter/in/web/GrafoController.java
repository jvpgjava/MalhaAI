package br.edu.malhaai.infrastructure.adapter.in.web;

import br.edu.malhaai.application.port.in.BuscarMenorCaminhoUseCase;
import br.edu.malhaai.application.port.in.CalcularCaminhoCriticoUseCase;
import br.edu.malhaai.application.port.in.ObterGrafoUseCase;
import br.edu.malhaai.application.port.in.OrientarPercursoUseCase;
import br.edu.malhaai.application.port.in.OrientarPercursoUseCase.OrientacaoPercursoResultado;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.GrafoCurricular;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.domain.service.CaminhoCriticoResultado;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.ArestaResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.CaminhoCriticoResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.CaminhoResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.DisciplinaOrientacaoResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.DisciplinaResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.GrafoResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.OrientacaoEstruturadaResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.OrientacaoRequest;
import br.edu.malhaai.infrastructure.adapter.in.web.dto.ApiDtos.OrientacaoResponse;
import br.edu.malhaai.infrastructure.adapter.in.web.security.SecurityContextUsuarioProvider;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
    private final OrientarPercursoUseCase orientarPercursoUseCase;
    private final SecurityContextUsuarioProvider usuarioProvider;

    public GrafoController(
            ObterGrafoUseCase obterGrafoUseCase,
            CalcularCaminhoCriticoUseCase calcularCaminhoCriticoUseCase,
            BuscarMenorCaminhoUseCase buscarMenorCaminhoUseCase,
            OrientarPercursoUseCase orientarPercursoUseCase,
            SecurityContextUsuarioProvider usuarioProvider
    ) {
        this.obterGrafoUseCase = obterGrafoUseCase;
        this.calcularCaminhoCriticoUseCase = calcularCaminhoCriticoUseCase;
        this.buscarMenorCaminhoUseCase = buscarMenorCaminhoUseCase;
        this.orientarPercursoUseCase = orientarPercursoUseCase;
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

    @PostMapping("/orientacao")
    public OrientacaoResponse orientar(@Valid @RequestBody OrientacaoRequest request) {
        OrientacaoPercursoResultado resultado = orientarPercursoUseCase.executar(
                usuarioProvider.currentUserId(),
                Semestre.de(request.semestre()),
                Optional.ofNullable(request.destinoPrioridadeId())
        );
        var orientacao = resultado.orientacao();
        return new OrientacaoResponse(
                resultado.semestre(),
                resultado.modo().name(),
                resultado.destinoId(),
                resultado.caminhoIds(),
                resultado.caminhoNomes(),
                resultado.proximasOfertadasIds(),
                resultado.proximasOfertadasNomes(),
                resultado.primeiraDisciplinaId(),
                resultado.primeiraDisciplinaNome(),
                new OrientacaoEstruturadaResponse(
                        orientacao.resumo(),
                        orientacao.ordemSugerida(),
                        orientacao.disciplinas().stream()
                                .map(d -> new DisciplinaOrientacaoResponse(
                                        d.nome(),
                                        d.porqueNessaOrdem(),
                                        d.sobre()
                                ))
                                .toList(),
                        orientacao.proximosPassos(),
                        orientacao.alertas(),
                        orientacao.estruturado()
                ),
                resultado.iaDisponivel(),
                resultado.roadmapIndexado(),
                List.of()
        );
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
