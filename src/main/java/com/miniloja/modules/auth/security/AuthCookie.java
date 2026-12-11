package com.miniloja.modules.auth.security;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/** Cookie que leva o JWT. HttpOnly: o JavaScript da página não consegue ler o token. */
@Component
public class AuthCookie {

    public static final String NAME = "miniloja_token";

    private final boolean secure;
    private final Duration maxAge;

    public AuthCookie(@Value("${app.auth.cookie-secure}") boolean secure,
                      @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        this.secure = secure;
        this.maxAge = Duration.ofMinutes(expirationMinutes);
    }

    public ResponseCookie create(String token) {
        return build(token, maxAge);
    }

    /** Mesmo nome e path, validade zero: o navegador apaga. */
    public ResponseCookie clear() {
        return build("", Duration.ZERO);
    }

    private ResponseCookie build(String value, Duration age) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(secure)          // só viaja em HTTPS
                .sameSite("Lax")         // não vai em POST vindo de outro site
                .path("/api")
                .maxAge(age)
                .build();
    }
}
