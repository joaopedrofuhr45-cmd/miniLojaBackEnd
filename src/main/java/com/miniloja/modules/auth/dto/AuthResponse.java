package com.miniloja.modules.auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.miniloja.modules.user.dto.UserResponse;

/** O JSON leva só o {@code user}; o token sai no cookie HttpOnly. */
public record AuthResponse(@JsonIgnore String token, UserResponse user) {
}
