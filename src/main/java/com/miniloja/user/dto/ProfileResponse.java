package com.miniloja.user.dto;

import com.miniloja.common.dto.AddressDto;
import com.miniloja.user.domain.Role;
import com.miniloja.user.domain.User;

/** Bate com {@code UserProfile} do front (usuário + endereço, que pode ser null). */
public record ProfileResponse(Long id, String name, String email, Role role, AddressDto address) {

    public static ProfileResponse from(User u) {
        return new ProfileResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(), AddressDto.from(u.getAddress()));
    }
}
