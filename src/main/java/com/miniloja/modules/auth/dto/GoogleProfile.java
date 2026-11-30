package com.miniloja.modules.auth.dto;

/** Dados já verificados do ID token do Google. */
public record GoogleProfile(String subject, String email, boolean emailVerified, String name) {
}
