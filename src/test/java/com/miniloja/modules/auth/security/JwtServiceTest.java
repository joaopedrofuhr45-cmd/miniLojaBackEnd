package com.miniloja.modules.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.miniloja.modules.user.domain.Role;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    static final String SECRET = "segredo-de-teste-com-mais-de-32-caracteres-ok";

    @Test
    void tokenValidoVoltaComIdEPerfil() {
        JwtService jwt = new JwtService(SECRET, 60);

        AuthenticatedUser user = jwt.validate(jwt.generateToken(42L, Role.ADMIN));

        assertThat(user.id()).isEqualTo(42L);
        assertThat(user.role()).isEqualTo(Role.ADMIN);
    }

    @Test
    void tokenAdulteradoEhRejeitado() {
        JwtService jwt = new JwtService(SECRET, 60);
        String token = jwt.generateToken(1L, Role.USER);
        String[] parts = token.split("\\.");
        String tampered = parts[0] + "." + parts[1] + "." + "A".repeat(parts[2].length());

        assertThatThrownBy(() -> jwt.validate(tampered)).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenAssinadoComOutroSegredoEhRejeitado() {
        String token = new JwtService("outro-segredo-totalmente-diferente-0123456789", 60).generateToken(1L, Role.USER);

        assertThatThrownBy(() -> new JwtService(SECRET, 60).validate(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenExpiradoEhRejeitado() {
        JwtService jwt = new JwtService(SECRET, -1);   // já nasce expirado

        assertThatThrownBy(() -> jwt.validate(jwt.generateToken(1L, Role.USER))).isInstanceOf(JwtException.class);
    }

    @Test
    void lixoNaoEhToken() {
        assertThatThrownBy(() -> new JwtService(SECRET, 60).validate("isso-nao-e-jwt"))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void segredoCurtoEhRecusadoNaInicializacao() {
        assertThatThrownBy(() -> new JwtService("curto", 60)).isInstanceOf(WeakKeyException.class);
    }
}
