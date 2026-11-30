package com.miniloja.modules.auth.security;

import com.miniloja.modules.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Em produção, a aplicação não sobe se o admin do seed (V3__seed_admin.sql) ainda tiver a senha de exemplo,
 * que está pública no repositório.
 */
@Component
@Profile("prod")
@RequiredArgsConstructor
class DefaultAdminGuard implements ApplicationRunner {

    private static final String SEED_EMAIL = "admin@miniloja.com";
    private static final String SEED_PASSWORD = "Admin@12345";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        userRepository.findByEmail(SEED_EMAIL)
                .filter(admin -> passwordEncoder.matches(SEED_PASSWORD, admin.getPasswordHash()))
                .ifPresent(admin -> {
                    throw new IllegalStateException(
                            "O admin " + SEED_EMAIL + " ainda usa a senha do seed. Troque a senha no banco antes de subir em produção.");
                });
    }
}
