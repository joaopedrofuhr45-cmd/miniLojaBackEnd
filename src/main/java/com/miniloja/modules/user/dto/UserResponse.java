package com.miniloja.modules.user.dto;

import com.miniloja.modules.user.domain.Role;

/** Bate com {@code AuthUser} do front. */
public record UserResponse(Long id, String name, String email, Role role) {
}
