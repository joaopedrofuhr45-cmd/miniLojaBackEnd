package com.miniloja.shared.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miniloja.shared.web.ApiError;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Rate limit por IP (janela fixa) com os contadores no Redis, não na memória da aplicação.
 * Passou do limite = 429 no mesmo formato {@link ApiError} do resto da API.
 * Se o Redis cair, a API continua respondendo (fail-open) e o erro vai para o log.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    /** INCR + EXPIRE numa operação só: sem corrida e sem chave eterna se a app cair entre os dois comandos. */
    private static final DefaultRedisScript<Long> INCR_WITH_TTL = new DefaultRedisScript<>("""
            local count = redis.call('INCR', KEYS[1])
            if count == 1 then
              redis.call('EXPIRE', KEYS[1], ARGV[1])
            end
            return count
            """, Long.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final boolean enabled;
    private final int windowSeconds;
    private final int maxRequests;
    private final int authMaxRequests;

    public RateLimitFilter(StringRedisTemplate redis,
                           ObjectMapper mapper,
                           @Value("${app.rate-limit.enabled}") boolean enabled,
                           @Value("${app.rate-limit.window-seconds}") int windowSeconds,
                           @Value("${app.rate-limit.max-requests}") int maxRequests,
                           @Value("${app.rate-limit.auth-max-requests}") int authMaxRequests) {
        this.redis = redis;
        this.mapper = mapper;
        this.enabled = enabled;
        this.windowSeconds = windowSeconds;
        this.maxRequests = maxRequests;
        this.authMaxRequests = authMaxRequests;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !enabled
                || HttpMethod.OPTIONS.matches(request.getMethod())   // preflight do CORS não conta
                || !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        boolean auth = request.getRequestURI().startsWith("/api/auth/");
        int limit = auth ? authMaxRequests : maxRequests;
        // login/cadastro têm balde próprio, para não gastar o limite geral (e vice-versa)
        String key = "rate:" + (auth ? "auth" : "api") + ":" + request.getRemoteAddr();

        Long count = increment(key);
        if (count != null && count > limit) {
            reject(request, response, key);
            return;
        }
        chain.doFilter(request, response);
    }

    private Long increment(String key) {
        try {
            return redis.execute(INCR_WITH_TTL, List.of(key), String.valueOf(windowSeconds));
        } catch (DataAccessException e) {
            log.warn("Redis indisponível, rate limit ignorado nesta requisição: {}", e.getMessage());
            return null;
        }
    }

    private void reject(HttpServletRequest request, HttpServletResponse response, String key) throws IOException {
        long retryAfter = windowSeconds;
        try {
            Long ttl = redis.getExpire(key);
            if (ttl != null && ttl > 0) {
                retryAfter = ttl;
            }
        } catch (DataAccessException ignored) {
            // mantém a janela inteira como estimativa
        }
        response.setStatus(429);
        response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfter));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        mapper.writeValue(response.getWriter(), ApiError.of(429, "TOO_MANY_REQUESTS",
                "Muitas requisições. Tente novamente em " + retryAfter + "s", request.getRequestURI()));
    }
}
