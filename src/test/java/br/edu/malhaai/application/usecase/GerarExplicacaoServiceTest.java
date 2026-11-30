package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.CalcularCaminhoCriticoUseCase;
import br.edu.malhaai.application.port.out.DisciplinaRepositoryPort;
import br.edu.malhaai.application.port.out.LlmPort;
import br.edu.malhaai.application.port.out.OrientacaoJsonParserPort;
import br.edu.malhaai.domain.exception.DisciplinaNaoEncontradaException;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.OrientacaoEstruturada;
import br.edu.malhaai.domain.service.CaminhoCriticoResultado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GerarExplicacaoServiceTest {

    @Mock
    private CalcularCaminhoCriticoUseCase calcularCaminhoCriticoUseCase;

    @Mock
    private DisciplinaRepositoryPort disciplinaRepository;

    @Mock
    private LlmPort llmPort;

    @Mock
    private OrientacaoJsonParserPort parserPort;

    @Test
    void deveFormatarExplicacaoComProximosPassosEAlertas() {
        when(disciplinaRepository.findById(5L))
                .thenReturn(Optional.of(new Disciplina(5L, "Estruturas de Dados", 3, 90)));
        when(calcularCaminhoCriticoUseCase.executar(Optional.empty(), Optional.empty()))
                .thenReturn(new CaminhoCriticoResultado(Map.of(5L, 3), 6, List.of(1L, 3L, 5L)));
        when(llmPort.gerarTexto(anyString(), anyString())).thenReturn("{}");
        when(parserPort.extrair(anyString(), anyString())).thenReturn(new OrientacaoEstruturada(
                "Disciplina central do percurso.",
                List.of(),
                List.of(),
                List.of("Priorizar no 3º semestre"),
                List.of("Reprovar atrasa a formatura em 1 semestre"),
                true
        ));

        GerarExplicacaoService service = new GerarExplicacaoService(
                calcularCaminhoCriticoUseCase,
                disciplinaRepository,
                llmPort,
                parserPort
        );

        String texto = service.executar(5L, Optional.empty(), Optional.empty());

        assertThat(texto)
                .contains("Disciplina central do percurso.")
                .contains("Próximos passos:")
                .contains("Alertas:");
    }

    @Test
    void deveLancarExcecaoQuandoDisciplinaNaoExiste() {
        when(disciplinaRepository.findById(99L)).thenReturn(Optional.empty());

        GerarExplicacaoService service = new GerarExplicacaoService(
                calcularCaminhoCriticoUseCase,
                disciplinaRepository,
                llmPort,
                parserPort
        );

        assertThatThrownBy(() -> service.executar(99L, Optional.empty(), Optional.empty()))
                .isInstanceOf(DisciplinaNaoEncontradaException.class);
    }
}
