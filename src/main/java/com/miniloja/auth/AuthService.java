package com.miniloja.auth;

import com.miniloja.auth.dto.AuthResponse;
import com.miniloja.auth.dto.LoginRequest;
import com.miniloja.auth.dto.RegisterRequest;
import com.miniloja.auth.security.JwtService;
import com.miniloja.shared.exception.ConflictException;
import com.miniloja.shared.exception.UnauthorizedException;
import com.miniloja.user.domain.Role;
import com.miniloja.user.domain.User;
import com.miniloja.user.domain.UserRepository;
import com.miniloja.user.mapper.UserMapper;
import java.util.Optional;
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
        Optional<User> found = userRepository.findByEmail(normalize(req.email()));

        // e-mail inexistente também paga o custo do BCrypt (hash falso): o tempo de resposta não revela quem tem conta
        String hash = found.map(User::getPasswordHash).orElseGet(this::dummyHash);
        boolean passwordOk = passwordEncoder.matches(req.password(), hash);

        // mesma mensagem para e-mail inexistente e senha errada
        if (found.isEmpty() || !passwordOk) {
            throw new UnauthorizedException("E-mail ou senha inválidos");
        }

        User user = found.get();
        if (passwordEncoder.upgradeEncoding(user.getPasswordHash())) {
            // hash antigo (custo menor): troca pelo atual aproveitando que a senha em texto está em mãos
            user.setPasswordHash(passwordEncoder.encode(req.password()));
        }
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
