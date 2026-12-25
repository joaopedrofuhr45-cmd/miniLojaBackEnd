package com.miniloja.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "E-mail é obrigatório")
        @Size(max = 255)
        String email,

        @NotBlank(message = "Senha é obrigatória")
        String password
) {
}
