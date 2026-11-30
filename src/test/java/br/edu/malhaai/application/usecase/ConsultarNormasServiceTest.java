package br.edu.malhaai.application.usecase;

import br.edu.malhaai.application.port.in.ConsultarNormasUseCase.RespostaNormas;
import br.edu.malhaai.application.port.out.EmbeddingPort;
import br.edu.malhaai.application.port.out.LlmPort;
import br.edu.malhaai.application.port.out.VectorStorePort;
import br.edu.malhaai.domain.exception.LlmIndisponivelException;
import br.edu.malhaai.domain.model.TrechoRecuperado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarNormasServiceTest {

    @Mock
    private EmbeddingPort embeddingPort;

    @Mock
    private VectorStorePort vectorStorePort;

    @Mock
    private LlmPort llmPort;

    @Test
    void deveEnveloparPerguntaComoDadoECitarFontesRecuperadas() {
        float[] vetor = new float[] {0.1f, 0.2f};
        List<TrechoRecuperado> fontes = List.of(
                new TrechoRecuperado(1L, "REA — elegibilidade", "Art. 42 do regimento.", 0.91)
        );
        when(embeddingPort.embedQuery("Quando posso pedir REA?")).thenReturn(vetor);
        when(vectorStorePort.buscarSimilares(vetor, 5)).thenReturn(fontes);
        when(llmPort.gerarTexto(anyString(), anyString())).thenReturn("Conforme Art. 42, faltando 1 ou 2 disciplinas.");

        ConsultarNormasService service = new ConsultarNormasService(embeddingPort, vectorStorePort, llmPort);
        RespostaNormas resposta = service.executar("Quando posso pedir REA?");

        ArgumentCaptor<String> userPromptCaptor = ArgumentCaptor.forClass(String.class);
        verify(llmPort).gerarTexto(anyString(), userPromptCaptor.capture());

        assertThat(userPromptCaptor.getValue()).contains("<<USER_DATA>>");
        assertThat(resposta.resposta()).contains("Art. 42");
        assertThat(resposta.fontes()).hasSize(1);
    }

    @Test
    void deveLancarLlmIndisponivelQuandoProvedorFalhar() {
        when(embeddingPort.embedQuery(anyString())).thenReturn(new float[] {0.1f});
        when(vectorStorePort.buscarSimilares(any(), anyInt())).thenReturn(List.of());
        when(llmPort.gerarTexto(anyString(), anyString())).thenThrow(new RuntimeException("timeout"));

        ConsultarNormasService service = new ConsultarNormasService(embeddingPort, vectorStorePort, llmPort);

        assertThatThrownBy(() -> service.executar("Como solicitar REA?"))
                .isInstanceOf(LlmIndisponivelException.class);
    }
}
