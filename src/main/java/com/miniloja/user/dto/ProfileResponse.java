package com.miniloja.user.dto;

import com.miniloja.common.dto.AddressDto;
import com.miniloja.user.domain.Role;

/** Bate com {@code UserProfile} do front (usuário + endereço, que pode ser null). */
public record ProfileResponse(Long id, String name, String email, Role role, AddressDto address) {
}
