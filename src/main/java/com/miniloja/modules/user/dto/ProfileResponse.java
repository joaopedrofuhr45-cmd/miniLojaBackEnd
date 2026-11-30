package com.miniloja.modules.user.dto;

import com.miniloja.shared.address.AddressDto;
import com.miniloja.modules.user.domain.Role;

/** Bate com {@code UserProfile} do front (usuário + endereço, que pode ser null). */
public record ProfileResponse(Long id, String name, String email, Role role, AddressDto address) {
}
