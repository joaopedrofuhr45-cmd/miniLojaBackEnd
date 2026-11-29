package com.miniloja.user.dto;

import com.miniloja.user.domain.Role;

/** Bate com {@code AuthUser} do front. */
public record UserResponse(Long id, String name, String email, Role role) {
}
