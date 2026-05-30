package com.kp.lanchat.repository;

import com.kp.lanchat.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Long> {
    /** Найти пользователя по его логину. */
    Optional<Users> findByUsername(String username);

    /** Найти пользователя по уникальному тегу. */
    Optional<Users> findByTag(String tag);

    /**
     * Поиск пользователей по подстроке в username или tag (регистр игнорируется).
     */
    List<Users> findByUsernameContainingIgnoreCaseOrTagContainingIgnoreCase(String username, String tag);
}
