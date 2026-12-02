package com.miniloja.modules.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miniloja.shared.ratelimit.RateLimitFilter;
import com.miniloja.shared.web.ApiError;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /** Custo do BCrypt (2^12 rounds). Hashes antigos com custo menor são regravados no próximo login. */
    private static final int BCRYPT_STRENGTH = 12;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtFilter, RateLimitFilter rateLimitFilter,
                                    ObjectMapper mapper) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())                        // seguro desligar: sem cookie de sessão, o token vai no header Authorization e o navegador não o envia sozinho
                .cors(Customizer.withDefaults())                     // usa o CorsConfigurationSource bean
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/auth/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/products/**", "/api/categories/**", "/api/store-info").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) ->
                                write(res, mapper, ApiError.of(401, "UNAUTHORIZED",
                                        "Token ausente, inválido ou expirado", req.getRequestURI())))
                        .accessDeniedHandler((req, res, ex) ->
                                write(res, mapper, ApiError.of(403, "FORBIDDEN",
                                        "Você não tem permissão para isso", req.getRequestURI()))))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                // antes do JWT (barra o flood sem gastar validação de token) e depois do CORS (o 429 sai com os headers de CORS)
                .addFilterBefore(rateLimitFilter, JwtAuthFilter.class)
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(BCRYPT_STRENGTH);
    }

    private static void write(HttpServletResponse res, ObjectMapper mapper, ApiError body) throws java.io.IOException {
        res.setStatus(body.status());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        mapper.writeValue(res.getWriter(), body);
    }
}
