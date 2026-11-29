package com.miniloja.auth;

import com.miniloja.auth.dto.AuthResponse;
import com.miniloja.auth.dto.LoginRequest;
import com.miniloja.auth.dto.RegisterRequest;
import com.miniloja.common.exception.ConflictException;
import com.miniloja.common.exception.UnauthorizedException;
import com.miniloja.security.JwtService;
import com.miniloja.user.Role;
import com.miniloja.user.User;
import com.miniloja.user.UserRepository;
import com.miniloja.user.dto.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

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

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        // mesma mensagem para e-mail inexistente e senha errada (não revela quais e-mails existem)
        User user = userRepository.findByEmail(normalize(req.email()))
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new UnauthorizedException("E-mail ou senha inválidos"));
        return toResponse(user);
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user.getId(), user.getRole()), UserResponse.from(user));
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase();
    }
}
