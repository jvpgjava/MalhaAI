package br.edu.malhaai.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "malhaai")
public record MalhaAiProperties(
        JwtProperties jwt,
        CorsProperties cors,
        SecurityProperties security,
        AiProperties ai
) {

    public record JwtProperties(String secret, long expirationMs) {
    }

    public record CorsProperties(String allowedOrigin) {
    }

    public record SecurityProperties(boolean trustProxy) {
    }

    public record AiProperties(ChatProperties chat, EmbeddingProperties embedding) {
    }

    public record ChatProperties(String baseUrl, String apiKey, String model, int timeoutSeconds) {
    }

    public record EmbeddingProperties(String provider, int dimensions, String modelUri, String tokenizerUri) {
    }
}
