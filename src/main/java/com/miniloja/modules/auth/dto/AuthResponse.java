package com.miniloja.modules.auth.dto;

import com.miniloja.modules.user.dto.UserResponse;

/** Bate com {@code AuthResponse} do front. */
public record AuthResponse(String token, UserResponse user) {
}
