package com.miniloja.modules.auth;

import com.miniloja.modules.auth.dto.AuthResponse;
import com.miniloja.modules.auth.dto.GoogleLoginRequest;
import com.miniloja.modules.auth.dto.LoginRequest;
import com.miniloja.modules.auth.dto.RegisterRequest;
import com.miniloja.modules.auth.security.AuthCookie;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AuthCookie authCookie;

    /** O cadastro também já entra logado. */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return withCookie(HttpStatus.CREATED, authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return withCookie(HttpStatus.OK, authService.login(request));
    }

    /** Recebe o ID token do Google e responde igual ao login normal. */
    @PostMapping("/google")
    public ResponseEntity<AuthResponse> google(@Valid @RequestBody GoogleLoginRequest request) {
        return withCookie(HttpStatus.OK, authService.googleLogin(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, authCookie.clear().toString()).build();
    }

    /** O front chama ao abrir, só para receber o cookie XSRF-TOKEN antes do primeiro POST. */
    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf() {
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<AuthResponse> withCookie(HttpStatus status, AuthResponse body) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, authCookie.create(body.token()).toString())
                .body(body);
    }
}
