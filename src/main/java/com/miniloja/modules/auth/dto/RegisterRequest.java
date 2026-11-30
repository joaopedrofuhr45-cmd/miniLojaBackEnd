package com.miniloja.modules.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Sem campo {@code role}: o cadastro público sempre cria USER. */
public record RegisterRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120, message = "Nome muito longo")
        String name,

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 255)
        String email,

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres")   // 72 = limite do BCrypt
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).+$", message = "A senha deve ter pelo menos uma letra e um número")
        String password
) {
}
