package br.edu.malhaai.infrastructure.config;

import br.edu.malhaai.application.port.in.AutenticarUsuarioUseCase;
import br.edu.malhaai.application.port.in.BuscarMenorCaminhoUseCase;
import br.edu.malhaai.application.port.in.CalcularCaminhoCriticoUseCase;
import br.edu.malhaai.application.port.in.ConsultarNormasUseCase;
import br.edu.malhaai.application.port.in.GerarExplicacaoUseCase;
import br.edu.malhaai.application.port.in.GerenciarMatrizUseCase;
import br.edu.malhaai.application.port.in.GerenciarOfertaUseCase;
import br.edu.malhaai.application.port.in.GerenciarProgressoUseCase;
import br.edu.malhaai.application.port.in.GerenciarUsuariosAdminUseCase;
import br.edu.malhaai.application.port.in.IndexarDocumentosUseCase;
import br.edu.malhaai.application.port.in.ObterGrafoUseCase;
import br.edu.malhaai.application.port.in.OrientarPercursoUseCase;
import br.edu.malhaai.application.port.in.VerificarElegibilidadeReaUseCase;
import br.edu.malhaai.application.port.out.AlunoProgressoRepositoryPort;
import br.edu.malhaai.application.port.out.ConflitoHorarioRepositoryPort;
import br.edu.malhaai.application.port.out.DisciplinaRepositoryPort;
import br.edu.malhaai.application.port.out.EmbeddingPort;
import br.edu.malhaai.application.port.out.LlmPort;
import br.edu.malhaai.application.port.out.OfertaSemestralRepositoryPort;
import br.edu.malhaai.application.port.out.OrientacaoJsonParserPort;
import br.edu.malhaai.application.port.out.PasswordHasherPort;
import br.edu.malhaai.application.port.out.PreRequisitoRepositoryPort;
import br.edu.malhaai.application.port.out.TokenProviderPort;
import br.edu.malhaai.application.port.out.UsuarioRepositoryPort;
import br.edu.malhaai.application.port.out.VectorStorePort;
import br.edu.malhaai.application.port.out.WebSearchPort;
import br.edu.malhaai.application.usecase.AutenticarUsuarioService;
import br.edu.malhaai.application.usecase.BuscarMenorCaminhoService;
import br.edu.malhaai.application.usecase.CalcularCaminhoCriticoService;
import br.edu.malhaai.application.usecase.ConsultarNormasService;
import br.edu.malhaai.application.usecase.GerarExplicacaoService;
import br.edu.malhaai.application.usecase.GerenciarMatrizService;
import br.edu.malhaai.application.usecase.GerenciarOfertaService;
import br.edu.malhaai.application.usecase.GerenciarProgressoService;
import br.edu.malhaai.application.usecase.GerenciarUsuariosAdminService;
import br.edu.malhaai.application.usecase.IndexarDocumentosService;
import br.edu.malhaai.application.usecase.ObterGrafoService;
import br.edu.malhaai.application.usecase.OrientarPercursoService;
import br.edu.malhaai.application.usecase.VerificarElegibilidadeReaService;
import br.edu.malhaai.domain.policy.RegraElegibilidadeRea;
import br.edu.malhaai.domain.service.BuscadorMenorCaminho;
import br.edu.malhaai.domain.service.CalculadorCaminhoCritico;
import br.edu.malhaai.domain.service.CaminhoCriticoDpCalculator;
import br.edu.malhaai.domain.service.DijkstraMenorCaminho;
import br.edu.malhaai.domain.service.KahnOrdenacaoTopologica;
import br.edu.malhaai.domain.service.OrdenacaoTopologica;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MalhaAiProperties.class)
public class UseCaseConfig {

    @Bean
    public OrdenacaoTopologica ordenacaoTopologica() {
        return new KahnOrdenacaoTopologica();
    }

    @Bean
    public CalculadorCaminhoCritico calculadorCaminhoCritico(OrdenacaoTopologica ordenacaoTopologica) {
        return new CaminhoCriticoDpCalculator(ordenacaoTopologica);
    }

    @Bean
    public BuscadorMenorCaminho buscadorMenorCaminho() {
        return new DijkstraMenorCaminho();
    }

    @Bean
    public RegraElegibilidadeRea regraElegibilidadeRea() {
        return new RegraElegibilidadeRea();
    }

    @Bean
    public ObterGrafoUseCase obterGrafoUseCase(
            DisciplinaRepositoryPort disciplinaRepository,
            PreRequisitoRepositoryPort preRequisitoRepository,
            OfertaSemestralRepositoryPort ofertaRepository
    ) {
        return new ObterGrafoService(disciplinaRepository, preRequisitoRepository, ofertaRepository);
    }

    @Bean
    public CalcularCaminhoCriticoUseCase calcularCaminhoCriticoUseCase(
            ObterGrafoUseCase obterGrafoUseCase,
            CalculadorCaminhoCritico calculadorCaminhoCritico,
            AlunoProgressoRepositoryPort progressoRepository
    ) {
        return new CalcularCaminhoCriticoService(obterGrafoUseCase, calculadorCaminhoCritico, progressoRepository);
    }

    @Bean
    public BuscarMenorCaminhoUseCase buscarMenorCaminhoUseCase(
            ObterGrafoUseCase obterGrafoUseCase,
            BuscadorMenorCaminho buscadorMenorCaminho,
            AlunoProgressoRepositoryPort progressoRepository
    ) {
        return new BuscarMenorCaminhoService(obterGrafoUseCase, buscadorMenorCaminho, progressoRepository);
    }

    @Bean
    public GerenciarMatrizUseCase gerenciarMatrizUseCase(
            DisciplinaRepositoryPort disciplinaRepository,
            PreRequisitoRepositoryPort preRequisitoRepository,
            ObterGrafoUseCase obterGrafoUseCase,
            OrdenacaoTopologica ordenacaoTopologica
    ) {
        return new GerenciarMatrizService(
                disciplinaRepository,
                preRequisitoRepository,
                obterGrafoUseCase,
                ordenacaoTopologica
        );
    }

    @Bean
    public GerenciarOfertaUseCase gerenciarOfertaUseCase(
            OfertaSemestralRepositoryPort ofertaRepository,
            DisciplinaRepositoryPort disciplinaRepository
    ) {
        return new GerenciarOfertaService(ofertaRepository, disciplinaRepository);
    }

    @Bean
    public GerenciarProgressoUseCase gerenciarProgressoUseCase(
            AlunoProgressoRepositoryPort progressoRepository,
            DisciplinaRepositoryPort disciplinaRepository
    ) {
        return new GerenciarProgressoService(progressoRepository, disciplinaRepository);
    }

    @Bean
    public VerificarElegibilidadeReaUseCase verificarElegibilidadeReaUseCase(
            DisciplinaRepositoryPort disciplinaRepository,
            AlunoProgressoRepositoryPort progressoRepository,
            OfertaSemestralRepositoryPort ofertaRepository,
            ConflitoHorarioRepositoryPort conflitoRepository,
            RegraElegibilidadeRea regraElegibilidadeRea
    ) {
        return new VerificarElegibilidadeReaService(
                disciplinaRepository,
                progressoRepository,
                ofertaRepository,
                conflitoRepository,
                regraElegibilidadeRea
        );
    }

    @Bean
    public AutenticarUsuarioUseCase autenticarUsuarioUseCase(
            UsuarioRepositoryPort usuarioRepository,
            PasswordHasherPort passwordHasher,
            TokenProviderPort tokenProvider
    ) {
        return new AutenticarUsuarioService(usuarioRepository, passwordHasher, tokenProvider);
    }

    @Bean
    public GerenciarUsuariosAdminUseCase gerenciarUsuariosAdminUseCase(
            UsuarioRepositoryPort usuarioRepository,
            PasswordHasherPort passwordHasher
    ) {
        return new GerenciarUsuariosAdminService(usuarioRepository, passwordHasher);
    }

    @Bean
    public GerarExplicacaoUseCase gerarExplicacaoUseCase(
            CalcularCaminhoCriticoUseCase calcularCaminhoCriticoUseCase,
            DisciplinaRepositoryPort disciplinaRepository,
            LlmPort llmPort,
            OrientacaoJsonParserPort parserPort
    ) {
        return new GerarExplicacaoService(
                calcularCaminhoCriticoUseCase,
                disciplinaRepository,
                llmPort,
                parserPort
        );
    }

    @Bean
    public ConsultarNormasUseCase consultarNormasUseCase(
            EmbeddingPort embeddingPort,
            VectorStorePort vectorStorePort,
            LlmPort llmPort
    ) {
        return new ConsultarNormasService(embeddingPort, vectorStorePort, llmPort);
    }

    @Bean
    public IndexarDocumentosUseCase indexarDocumentosUseCase(
            VectorStorePort vectorStorePort,
            EmbeddingPort embeddingPort
    ) {
        return new IndexarDocumentosService(vectorStorePort, embeddingPort);
    }

    @Bean
    public OrientarPercursoUseCase orientarPercursoUseCase(
            ObterGrafoUseCase obterGrafoUseCase,
            BuscarMenorCaminhoUseCase buscarMenorCaminhoUseCase,
            CalcularCaminhoCriticoUseCase calcularCaminhoCriticoUseCase,
            OfertaSemestralRepositoryPort ofertaRepository,
            AlunoProgressoRepositoryPort progressoRepository,
            EmbeddingPort embeddingPort,
            VectorStorePort vectorStorePort,
            LlmPort llmPort,
            OrientacaoJsonParserPort parserPort,
            WebSearchPort webSearchPort
    ) {
        return new OrientarPercursoService(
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
}
