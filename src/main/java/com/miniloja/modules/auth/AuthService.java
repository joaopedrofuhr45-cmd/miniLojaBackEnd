package com.miniloja.modules.auth;

import com.miniloja.modules.auth.dto.AuthResponse;
import com.miniloja.modules.auth.dto.GoogleLoginRequest;
import com.miniloja.modules.auth.dto.GoogleProfile;
import com.miniloja.modules.auth.dto.LoginRequest;
import com.miniloja.modules.auth.dto.RegisterRequest;
import com.miniloja.modules.auth.security.GoogleTokenVerifier;
import com.miniloja.modules.auth.security.JwtService;
import com.miniloja.modules.auth.security.RateLimiter;
import com.miniloja.shared.exception.ConflictException;
import com.miniloja.shared.exception.TooManyRequestsException;
import com.miniloja.shared.exception.UnauthorizedException;
import com.miniloja.modules.user.domain.Role;
import com.miniloja.modules.user.domain.User;
import com.miniloja.modules.user.domain.UserRepository;
import com.miniloja.modules.user.mapper.UserMapper;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final GoogleTokenVerifier googleTokenVerifier;

    /**
     * Segunda trava, além do limite por IP: 5 tentativas a cada 15 minutos por e-mail, contra ataque
     * distribuído (muitos IPs, mesma conta). Em memória: vale para UMA instância da API.
     */
    private final RateLimiter loginLimiter = new RateLimiter(5, Duration.ofMinutes(15), Clock.systemUTC());

    /** Hash descartável, criado sob demanda (não é final, então fica fora do construtor do Lombok). */
    private volatile String dummyHash;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = normalize(req.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("E-mail já cadastrado");
        }

        // role NUNCA vem do request: cadastro público é sempre USER
        User user = new User(req.name().trim(), email, passwordEncoder.encode(req.password()), Role.USER);
        userRepository.save(user);
        return toResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        String email = normalize(req.email());
        // conta antes de conferir a senha: pedidos simultâneos não passam do limite
        if (!loginLimiter.tryAcquire(email)) {
            throw new TooManyRequestsException("Muitas tentativas para esta conta. Espere 15 minutos.");
        }
        Optional<User> found = userRepository.findByEmail(email);

        // e-mail inexistente também paga o custo do BCrypt (hash falso): o tempo de resposta não revela quem tem conta
        String hash = found.map(User::getPasswordHash).orElseGet(this::dummyHash);
        boolean passwordOk = passwordEncoder.matches(req.password(), hash);

        // mesma mensagem para e-mail inexistente e senha errada
        if (found.isEmpty() || !passwordOk) {
            throw new UnauthorizedException("E-mail ou senha inválidos");
        }

        loginLimiter.reset(email);
        User user = found.get();
        if (passwordEncoder.upgradeEncoding(user.getPasswordHash())) {
            // hash antigo (custo menor): troca pelo atual aproveitando que a senha em texto está em mãos
            user.setPasswordHash(passwordEncoder.encode(req.password()));
        }
        return toResponse(user);
    }

    /**
     * Entra (ou cria a conta) com um ID token do Google. Ordem: 1) já vinculado ao google_id; 2) mesmo e-mail
     * (só vincula porque o Google garantiu {@code email_verified}); 3) conta nova com senha aleatória inutilizável.
     */
    @Transactional
    public AuthResponse googleLogin(GoogleLoginRequest req) {
        GoogleProfile profile = googleTokenVerifier.verify(req.credential());
        if (!profile.emailVerified()) {
            throw new UnauthorizedException("E-mail da conta Google não verificado");
        }
        String email = normalize(profile.email());

        User user = userRepository.findByGoogleId(profile.subject())
                .or(() -> userRepository.findByEmail(email).map(existing -> {
                    existing.setGoogleId(profile.subject());
                    return existing;
                }))
                .orElseGet(() -> {
                    // senha aleatória que ninguém conhece: a conta só entra pelo Google (ou por "esqueci a senha", futuramente)
                    String unusable = passwordEncoder.encode(UUID.randomUUID().toString());
                    User created = new User(profile.name().trim(), email, unusable, Role.USER);
                    created.setGoogleId(profile.subject());
                    return userRepository.save(created);
                });
        return toResponse(user);
    }

    private String dummyHash() {
        String hash = dummyHash;
        if (hash == null) {
            hash = passwordEncoder.encode("senha-falsa-so-para-gastar-tempo");
            dummyHash = hash;
        }
        return hash;
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user.getId(), user.getRole()), userMapper.toResponse(user));
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase();
    }
}
