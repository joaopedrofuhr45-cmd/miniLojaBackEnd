package com.miniloja.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;

/** {@code credential} é o ID token (JWT) que o Google entrega ao botão "Entrar com Google" no front. */
public record GoogleLoginRequest(@NotBlank String credential) {
}
