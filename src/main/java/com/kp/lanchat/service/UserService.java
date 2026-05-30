package com.kp.lanchat.service;

import com.kp.lanchat.dto.user.UserResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Сервис для работы с пользователями: поиск, профиль и загрузка аватаров.
 */
public interface UserService {
    /** Поиск пользователей по подстроке логина или тега. */
    List<UserResponse> search(String q);

    /** Получить информацию о пользователе по логину. */
    UserResponse me(String username);

    /** Загрузить и сохранить аватар для пользователя. */
    UserResponse uploadAvatar(String username, MultipartFile file);
}
