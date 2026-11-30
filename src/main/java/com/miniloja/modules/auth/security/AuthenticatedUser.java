package com.miniloja.modules.auth.security;

import com.miniloja.modules.user.domain.Role;

/** Usuário logado, extraído do JWT (principal do SecurityContext). */
public record AuthenticatedUser(Long id, Role role) {
}
