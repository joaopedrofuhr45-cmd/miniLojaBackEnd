package com.miniloja.auth.security;

import com.miniloja.user.domain.Role;

/** Usuário logado, extraído do JWT (principal do SecurityContext). */
public record AuthenticatedUser(Long id, Role role) {
}
