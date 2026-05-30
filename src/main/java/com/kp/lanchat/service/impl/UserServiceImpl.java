package com.kp.lanchat.service.impl;

import com.kp.lanchat.dto.user.UserResponse;
import com.kp.lanchat.entity.Users;
import com.kp.lanchat.repository.UsersRepository;
import com.kp.lanchat.service.FileStorageService;
import com.kp.lanchat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    /**
     * Реализация логики пользователей: поиск, получение профиля и загрузка аватаров.
     */

    private final UsersRepository usersRepository;
    private final FileStorageService fileStorageService;

    @Override
    public List<UserResponse> search(String q) {
        // Поиск пользователей по подстроке username или tag
        return usersRepository.findByUsernameContainingIgnoreCaseOrTagContainingIgnoreCase(q, q)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public UserResponse me(String username) {
        Users user = usersRepository.findByUsername(username).orElseThrow();
        return toDto(user);
    }

    @Override
    @Transactional
    public UserResponse uploadAvatar(String username, MultipartFile file) {
        // Загрузка аватара: сохраняем файл через FileStorageService и обновляем сущность
        Users user = usersRepository.findByUsername(username).orElseThrow();
        try {
            String avatarUrl = fileStorageService.storeAvatar(file, user.getId());
            user.setAvatarUrl(avatarUrl);
            usersRepository.save(user);
            return toDto(user);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store avatar: " + ex.getMessage());
        }
    }

    private UserResponse toDto(Users u) {
        return UserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .tag(u.getTag())
                .displayName(u.getDisplayName())
                .avatarUrl(u.getAvatarUrl())
                .lastKnownIp(u.getLastKnownIp())
                .build();
    }
}
