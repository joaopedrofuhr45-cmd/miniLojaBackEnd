package com.miniloja.modules.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.miniloja.modules.auth.dto.AuthResponse;
import com.miniloja.modules.auth.dto.LoginRequest;
import com.miniloja.modules.auth.dto.RegisterRequest;
import com.miniloja.modules.auth.dto.GoogleLoginRequest;
import com.miniloja.modules.auth.dto.GoogleProfile;
import com.miniloja.modules.auth.security.GoogleTokenVerifier;
import com.miniloja.modules.auth.security.JwtService;
import com.miniloja.shared.address.AddressMapper;
import com.miniloja.shared.exception.ConflictException;
import com.miniloja.shared.exception.TooManyRequestsException;
import com.miniloja.shared.exception.UnauthorizedException;
import com.miniloja.modules.user.domain.Role;
import com.miniloja.modules.user.domain.User;
import com.miniloja.modules.user.domain.UserRepository;
import com.miniloja.modules.user.mapper.UserMapper;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock GoogleTokenVerifier googleTokenVerifier;

    final PasswordEncoder encoder = new BCryptPasswordEncoder();
    final JwtService jwtService = new JwtService("segredo-de-teste-com-mais-de-32-caracteres-ok", 60);

    AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(userRepository, encoder, jwtService, new UserMapper(new AddressMapper()), googleTokenVerifier);
    }

    @Test
    void cadastroSempreCriaUserComSenhaHasheadaEEmailNormalizado() {
        when(userRepository.existsByEmail("joao@email.com")).thenReturn(false);

        AuthResponse r = service.register(new RegisterRequest(" João ", "  Joao@Email.com ", "senha12345"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getRole()).isEqualTo(Role.USER);
        assertThat(saved.getEmail()).isEqualTo("joao@email.com");
        assertThat(saved.getName()).isEqualTo("João");
        assertThat(saved.getPasswordHash()).isNotEqualTo("senha12345");
        assertThat(encoder.matches("senha12345", saved.getPasswordHash())).isTrue();
        assertThat(r.token()).isNotBlank();
    }

    @Test
    void emailDuplicadoEhConflito() {
        when(userRepository.existsByEmail("joao@email.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterRequest("João", "joao@email.com", "senha12345")))
                .isInstanceOf(ConflictException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginCorretoDevolveTokenValido() {
        User user = new User("João", "joao@email.com", encoder.encode("senha12345"), Role.USER);
        setId(user, 7L);   // o id vem do banco; no teste injetamos
        when(userRepository.findByEmail("joao@email.com")).thenReturn(Optional.of(user));

        AuthResponse r = service.login(new LoginRequest("JOAO@email.com", "senha12345"));

        assertThat(r.user().email()).isEqualTo("joao@email.com");
        assertThat(jwtService.validate(r.token()).id()).isEqualTo(7L);
        assertThat(jwtService.validate(r.token()).role()).isEqualTo(Role.USER);
    }

    @Test
    void cincoSenhasErradasBloqueiamOEmailMesmoComSenhaCerta() {
        User user = new User("João", "joao@email.com", encoder.encode("senha12345"), Role.USER);
        setId(user, 7L);
        when(userRepository.findByEmail("joao@email.com")).thenReturn(Optional.of(user));

        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> service.login(new LoginRequest("joao@email.com", "errada")))
                    .isInstanceOf(UnauthorizedException.class);
        }

        assertThatThrownBy(() -> service.login(new LoginRequest(" JOAO@email.com ", "senha12345")))
                .isInstanceOf(TooManyRequestsException.class);
    }

    @Test
    void loginCertoZeraOContadorDeTentativas() {
        User user = new User("João", "joao@email.com", encoder.encode("senha12345"), Role.USER);
        setId(user, 7L);
        when(userRepository.findByEmail("joao@email.com")).thenReturn(Optional.of(user));

        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < 4; i++) {
                assertThatThrownBy(() -> service.login(new LoginRequest("joao@email.com", "errada")))
                        .isInstanceOf(UnauthorizedException.class);
            }
            assertThat(service.login(new LoginRequest("joao@email.com", "senha12345")).token()).isNotBlank();
        }
    }

    private static void setId(User user, Long id) {
        try {
            var f = User.class.getDeclaredField("id");
            f.setAccessible(true);
            f.set(user, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    void senhaErradaEEmailInexistenteDaoMesmaMensagem() {
        User user = new User("João", "joao@email.com", encoder.encode("senha12345"), Role.USER);
        when(userRepository.findByEmail("joao@email.com")).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("x@email.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("joao@email.com", "errada")))
                .isInstanceOf(UnauthorizedException.class).hasMessage("E-mail ou senha inválidos");
        assertThatThrownBy(() -> service.login(new LoginRequest("x@email.com", "qualquer")))
                .isInstanceOf(UnauthorizedException.class).hasMessage("E-mail ou senha inválidos");
    }

    @Test
    void googleCriaContaNovaComSenhaInutilizavel() {
        when(googleTokenVerifier.verify("tok")).thenReturn(new GoogleProfile("sub-1", "Ana@Gmail.com", true, "Ana"));
        when(userRepository.findByGoogleId("sub-1")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("ana@gmail.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        AuthResponse r = service.googleLogin(new GoogleLoginRequest("tok"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getGoogleId()).isEqualTo("sub-1");
        assertThat(captor.getValue().getEmail()).isEqualTo("ana@gmail.com");
        assertThat(captor.getValue().getRole()).isEqualTo(Role.USER);
        assertThat(r.token()).isNotBlank();
    }

    @Test
    void googleVinculaContaExistenteDoMesmoEmail() {
        User existing = new User("Ana", "ana@gmail.com", encoder.encode("senha12345"), Role.USER);
        when(googleTokenVerifier.verify("tok")).thenReturn(new GoogleProfile("sub-1", "ana@gmail.com", true, "Ana"));
        when(userRepository.findByGoogleId("sub-1")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("ana@gmail.com")).thenReturn(Optional.of(existing));

        service.googleLogin(new GoogleLoginRequest("tok"));

        assertThat(existing.getGoogleId()).isEqualTo("sub-1");
        verify(userRepository, never()).save(any());
    }

    @Test
    void googleComEmailNaoVerificadoEhRecusado() {
        when(googleTokenVerifier.verify("tok")).thenReturn(new GoogleProfile("sub-1", "ana@gmail.com", false, "Ana"));

        assertThatThrownBy(() -> service.googleLogin(new GoogleLoginRequest("tok")))
                .isInstanceOf(UnauthorizedException.class);
        verify(userRepository, never()).save(any());
    }
}
