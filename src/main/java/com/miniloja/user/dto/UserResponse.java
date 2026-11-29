package com.miniloja.user.dto;

import com.miniloja.user.domain.Role;
import com.miniloja.user.domain.User;

/** Bate com {@code AuthUser} do front. */
public record UserResponse(Long id, String name, String email, Role role) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole());
    }
}
