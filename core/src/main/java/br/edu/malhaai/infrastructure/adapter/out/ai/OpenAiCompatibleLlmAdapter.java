package br.edu.malhaai.infrastructure.adapter.out.ai;

import br.edu.malhaai.application.port.out.LlmPort;
import br.edu.malhaai.domain.exception.LlmIndisponivelException;
import br.edu.malhaai.infrastructure.config.MalhaAiProperties;
import br.edu.malhaai.infrastructure.config.MalhaAiProperties.ChatProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

@Component
public class OpenAiCompatibleLlmAdapter implements LlmPort {

    private final RestClient restClient;
    private final String model;
    private final boolean configured;

    public OpenAiCompatibleLlmAdapter(MalhaAiProperties properties) {
        ChatProperties chat = properties.ai().chat();
        this.model = chat.model();
        String apiKey = chat.apiKey();
        if (apiKey == null || apiKey.isBlank()) {
            this.configured = false;
            this.restClient = null;
            return;
        }
        int timeoutSeconds = chat.timeoutSeconds() > 0 ? chat.timeoutSeconds() : 45;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        String baseUrl = chat.baseUrl().endsWith("/")
                ? chat.baseUrl().substring(0, chat.baseUrl().length() - 1)
                : chat.baseUrl();

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
        this.configured = true;
    }

    @Override
    public String gerarTexto(String systemPrompt, String userPrompt) {
        if (!configured) {
            throw new LlmIndisponivelException("CRJ_API_KEY não configurada");
        }
        ChatCompletionRequest payload = new ChatCompletionRequest(
                model,
                List.of(
                        new ChatMessage("system", systemPrompt),
                        new ChatMessage("user", userPrompt)
                ),
                0.2
        );
        try {
            ChatCompletionResponse response = restClient.post()
                    .uri("/chat/completions")
                    .body(payload)
                    .retrieve()
                    .body(ChatCompletionResponse.class);
            if (response == null || response.choices() == null || response.choices().isEmpty()) {
                throw new LlmIndisponivelException("Resposta vazia do provedor de LLM");
            }
            ChatMessage message = response.choices().getFirst().message();
            if (message == null || message.content() == null || message.content().isBlank()) {
                throw new LlmIndisponivelException("Conteúdo vazio retornado pelo LLM");
            }
            return message.content();
        } catch (LlmIndisponivelException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new LlmIndisponivelException("Serviço de LLM indisponível", e);
        }
    }

    private record ChatMessage(String role, String content) {
    }

    private record ChatCompletionRequest(String model, List<ChatMessage> messages, double temperature) {
    }

    private record ChatChoice(ChatMessage message) {
    }

    private record ChatCompletionResponse(List<ChatChoice> choices) {
    }
}
