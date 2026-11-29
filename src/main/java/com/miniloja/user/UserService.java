package com.miniloja.user;

import com.miniloja.common.exception.NotFoundException;
import com.miniloja.user.domain.User;
import com.miniloja.user.domain.UserRepository;
import com.miniloja.user.dto.ProfileResponse;
import com.miniloja.user.dto.UpdateProfileRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public ProfileResponse me(Long userId) {
        return ProfileResponse.from(find(userId));
    }

    @Transactional
    public ProfileResponse update(Long userId, UpdateProfileRequest req) {
        User user = find(userId);
        user.setName(req.name().trim());
        if (req.address() != null) {
            user.setAddress(req.address().toEmbeddable());
        }
        return ProfileResponse.from(user);
    }

    private User find(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
    }
}
