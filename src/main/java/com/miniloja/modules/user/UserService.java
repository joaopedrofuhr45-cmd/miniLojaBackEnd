package com.miniloja.modules.user;

import com.miniloja.shared.exception.NotFoundException;
import com.miniloja.modules.user.domain.User;
import com.miniloja.modules.user.domain.UserRepository;
import com.miniloja.modules.user.dto.ProfileResponse;
import com.miniloja.modules.user.dto.UpdateProfileRequest;
import com.miniloja.modules.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public ProfileResponse me(Long userId) {
        return userMapper.toProfile(find(userId));
    }

    @Transactional
    public ProfileResponse update(Long userId, UpdateProfileRequest req) {
        User user = find(userId);
        userMapper.updateProfile(user, req);
        return userMapper.toProfile(user);
    }

    private User find(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
    }
}
