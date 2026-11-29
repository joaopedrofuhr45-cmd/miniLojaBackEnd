package com.miniloja.security;

import com.miniloja.user.Role;

/** Usuário logado, extraído do JWT (principal do SecurityContext). */
public record AuthenticatedUser(Long id, Role role) {
}
