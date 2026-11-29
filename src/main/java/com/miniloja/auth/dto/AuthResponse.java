package com.miniloja.auth.dto;

import com.miniloja.user.dto.UserResponse;

/** Bate com {@code AuthResponse} do front. */
public record AuthResponse(String token, UserResponse user) {
}
