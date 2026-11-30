package br.edu.malhaai.infrastructure.adapter.out.security;

import br.edu.malhaai.application.port.out.TokenProviderPort;
import br.edu.malhaai.domain.model.Papel;
import br.edu.malhaai.domain.model.Usuario;
import br.edu.malhaai.infrastructure.config.MalhaAiProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Component
public class JwtTokenProviderAdapter implements TokenProviderPort {

    private static final String CLAIM_EMAIL = "email";
    private static final String CLAIM_PAPEL = "papel";

    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtTokenProviderAdapter(MalhaAiProperties properties) {
        byte[] keyBytes = properties.jwt().secret().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT secret deve possuir ao menos 32 bytes (256 bits)");
        }
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = properties.jwt().expirationMs();
    }

    public record JwtClaims(UUID usuarioId, String email, Papel papel) {
    }

    @Override
    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
                .subject(usuario.id().toString())
                .claim(CLAIM_EMAIL, usuario.email().valor())
                .claim(CLAIM_PAPEL, usuario.papel().name())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(agora.plusMillis(expirationMs)))
                .signWith(secretKey)
                .compact();
    }

    public Optional<JwtClaims> validar(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            UUID usuarioId = UUID.fromString(claims.getSubject());
            String email = claims.get(CLAIM_EMAIL, String.class);
            Papel papel = Papel.valueOf(claims.get(CLAIM_PAPEL, String.class));
            return Optional.of(new JwtClaims(usuarioId, email, papel));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
