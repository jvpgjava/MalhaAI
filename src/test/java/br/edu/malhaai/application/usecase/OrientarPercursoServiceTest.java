package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.BuscarMenorCaminhoUseCase;
import br.edu.malhaai.application.port.in.CalcularCaminhoCriticoUseCase;
import br.edu.malhaai.application.port.in.ObterGrafoUseCase;
import br.edu.malhaai.application.port.in.OrientarPercursoUseCase.OrientacaoPercursoResultado;
import br.edu.malhaai.application.port.out.AlunoProgressoRepositoryPort;
import br.edu.malhaai.application.port.out.EmbeddingPort;
import br.edu.malhaai.application.port.out.LlmPort;
import br.edu.malhaai.application.port.out.OfertaSemestralRepositoryPort;
import br.edu.malhaai.application.port.out.OrientacaoJsonParserPort;
import br.edu.malhaai.application.port.out.VectorStorePort;
import br.edu.malhaai.application.port.out.WebSearchPort;
import br.edu.malhaai.domain.exception.LlmIndisponivelException;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.DisciplinaOrientacao;
import br.edu.malhaai.domain.model.GrafoCurricular;
import br.edu.malhaai.domain.model.ModoOrientacao;
import br.edu.malhaai.domain.model.OrientacaoEstruturada;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.domain.service.CaminhoCriticoResultado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrientarPercursoServiceTest {

    @Mock
    private ObterGrafoUseCase obterGrafoUseCase;
    @Mock
    private BuscarMenorCaminhoUseCase buscarMenorCaminhoUseCase;
    @Mock
    private CalcularCaminhoCriticoUseCase calcularCaminhoCriticoUseCase;
    @Mock
    private OfertaSemestralRepositoryPort ofertaRepository;
    @Mock
    private AlunoProgressoRepositoryPort progressoRepository;
    @Mock
    private EmbeddingPort embeddingPort;
    @Mock
    private VectorStorePort vectorStorePort;
    @Mock
    private LlmPort llmPort;
    @Mock
    private OrientacaoJsonParserPort parserPort;
    @Mock
    private WebSearchPort webSearchPort;

    private OrientarPercursoService service;
    private GrafoCurricular grafo;

    @BeforeEach
    void setUp() {
        grafo = new GrafoCurricular();
        grafo.adicionarDisciplina(new Disciplina(1L, "Introdução à Computação", 1, 60));
        grafo.adicionarDisciplina(new Disciplina(2L, "Programação I", 2, 90));
        grafo.adicionarAresta(1L, 2L);

        service = new OrientarPercursoService(
                obterGrafoUseCase,
                buscarMenorCaminhoUseCase,
                calcularCaminhoCriticoUseCase,
                ofertaRepository,
                progressoRepository,
                embeddingPort,
                vectorStorePort,
                llmPort,
                parserPort,
                webSearchPort
        );
    }

    @Test
    void deveRetornarFallbackDeterministicoQuandoLlmEstaIndisponivel() {
        UUID alunoId = UUID.randomUUID();
        Semestre semestre = Semestre.de("2026.1");

        when(obterGrafoUseCase.executar(Optional.empty())).thenReturn(grafo);
        when(ofertaRepository.findDisciplinaIdsOfertadas(Optional.of(semestre))).thenReturn(Set.of(1L, 2L));
        when(progressoRepository.findByUsuarioId(alunoId)).thenReturn(Optional.empty());
        when(calcularCaminhoCriticoUseCase.executar(Optional.empty(), Optional.of(alunoId)))
                .thenReturn(new CaminhoCriticoResultado(Map.of(1L, 1, 2L, 2), 2, List.of(1L, 2L)));
        when(webSearchPort.buscar(anyString(), anyInt())).thenReturn(List.of());
        when(embeddingPort.embedQuery(anyString())).thenThrow(new LlmIndisponivelException("offline"));
        when(embeddingPort.embedPassage(anyString())).thenThrow(new LlmIndisponivelException("offline"));
        when(llmPort.gerarTexto(anyString(), anyString())).thenThrow(new LlmIndisponivelException("offline"));

        OrientacaoPercursoResultado resultado = service.executar(alunoId, semestre, Optional.empty());

        assertThat(resultado.iaDisponivel()).isFalse();
        assertThat(resultado.modo()).isEqualTo(ModoOrientacao.INICIANTE);
        assertThat(resultado.primeiraDisciplinaId()).isEqualTo(1L);
        assertThat(resultado.orientacao().ordemSugerida())
                .containsExactly("Introdução à Computação", "Programação I");
    }

    @Test
    void deveFiltrarDisciplinasInventadasPeloLlm() {
        UUID alunoId = UUID.randomUUID();
        Semestre semestre = Semestre.de("2026.1");

        when(obterGrafoUseCase.executar(Optional.empty())).thenReturn(grafo);
        when(ofertaRepository.findDisciplinaIdsOfertadas(Optional.of(semestre))).thenReturn(Set.of(1L, 2L));
        when(progressoRepository.findByUsuarioId(alunoId)).thenReturn(Optional.empty());
        when(buscarMenorCaminhoUseCase.executar(2L, Optional.empty(), alunoId, Optional.empty()))
                .thenReturn(List.of(1L, 2L));
        when(webSearchPort.buscar(anyString(), anyInt())).thenReturn(List.of());
        when(embeddingPort.embedQuery(anyString())).thenReturn(new float[] {0.1f});
        when(embeddingPort.embedPassage(anyString())).thenReturn(new float[] {0.1f});
        when(vectorStorePort.buscarSimilares(new float[] {0.1f}, 8)).thenReturn(List.of());
        when(llmPort.gerarTexto(anyString(), anyString())).thenReturn("{}");
        when(parserPort.extrair(anyString(), anyString())).thenReturn(new OrientacaoEstruturada(
                "Siga o trajeto sugerido.",
                List.of("Disciplina Inventada", "Programação I", "Introdução à Computação"),
                List.of(new DisciplinaOrientacao("Disciplina Inventada", "x", "y")),
                List.of(),
                List.of(),
                true
        ));

        OrientacaoPercursoResultado resultado = service.executar(alunoId, semestre, Optional.of(2L));

        assertThat(resultado.iaDisponivel()).isTrue();
        assertThat(resultado.modo()).isEqualTo(ModoOrientacao.PRIORIDADE);
        assertThat(resultado.orientacao().ordemSugerida())
                .containsExactly("Introdução à Computação", "Programação I")
                .doesNotContain("Disciplina Inventada");
    }
}
