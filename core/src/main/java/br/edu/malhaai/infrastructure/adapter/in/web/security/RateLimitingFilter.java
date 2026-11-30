package br.edu.malhaai.infrastructure.adapter.in.web.security;

import br.edu.malhaai.infrastructure.config.MalhaAiProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private static final long WINDOW_MS = 60_000L;
    private static final int MAX_BUCKETS_BEFORE_SWEEP = 1_000;

    private final Map<String, Deque<Long>> requestsByKey = new ConcurrentHashMap<>();
    private final boolean trustProxy;

    public RateLimitingFilter(MalhaAiProperties properties) {
        this.trustProxy = properties.security().trustProxy();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return bucketFor(request.getRequestURI()) == null;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        Bucket bucket = bucketFor(request.getRequestURI());
        if (bucket == null) {
            filterChain.doFilter(request, response);
            return;
        }

        long now = Instant.now().toEpochMilli();
        if (requestsByKey.size() > MAX_BUCKETS_BEFORE_SWEEP) {
            evictExpiredBuckets(now);
        }

        String key = bucket.name() + "|" + clientIp(request);
        Deque<Long> timestamps = requestsByKey.computeIfAbsent(key, _ -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && now - timestamps.peekFirst() > WINDOW_MS) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= bucket.maxPerMinute()) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write(
                        "{\"message\":\"Limite de requisições excedido. Tente novamente em breve.\"}"
                );
                return;
            }
            timestamps.addLast(now);
        }
        filterChain.doFilter(request, response);
    }

    private void evictExpiredBuckets(long now) {
        requestsByKey.entrySet().removeIf(entry -> {
            Deque<Long> queue = entry.getValue();
            synchronized (queue) {
                while (!queue.isEmpty() && now - queue.peekFirst() > WINDOW_MS) {
                    queue.pollFirst();
                }
                return queue.isEmpty();
            }
        });
    }

    private static Bucket bucketFor(String path) {
        if (path == null) {
            return null;
        }
        if (path.startsWith("/api/auth/login") || path.startsWith("/api/auth/cadastro")) {
            return Bucket.AUTH;
        }
        if (path.startsWith("/api/admin")) {
            return Bucket.ADMIN;
        }
        if (path.startsWith("/api/documentos")) {
            return Bucket.DOCS;
        }
        if (path.startsWith("/api/explicacao")
                || path.startsWith("/api/perguntas")
                || path.startsWith("/api/grafo/orientacao")) {
            return Bucket.LLM;
        }
        return null;
    }

    private String clientIp(HttpServletRequest request) {
        if (trustProxy) {
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }

    private enum Bucket {
        AUTH(10),
        ADMIN(30),
        DOCS(10),
        LLM(20);

        private final int maxPerMinute;

        Bucket(int maxPerMinute) {
            this.maxPerMinute = maxPerMinute;
        }

        int maxPerMinute() {
            return maxPerMinute;
        }
    }
}
