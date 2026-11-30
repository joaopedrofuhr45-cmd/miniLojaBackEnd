package com.miniloja.modules.user.mapper;

import com.miniloja.shared.address.AddressMapper;
import com.miniloja.modules.user.domain.User;
import com.miniloja.modules.user.dto.ProfileResponse;
import com.miniloja.modules.user.dto.UpdateProfileRequest;
import com.miniloja.modules.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final AddressMapper addressMapper;

    public UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole());
    }

    public ProfileResponse toProfile(User u) {
        return new ProfileResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(), addressMapper.toDto(u.getAddress()));
    }

    /** Aplica o PUT do perfil na entidade: nome sempre, endereço só se veio no request. */
    public void updateProfile(User user, UpdateProfileRequest req) {
        user.setName(req.name().trim());
        if (req.address() != null) {
            user.setAddress(addressMapper.toEntity(req.address()));
        }
    }
}
