package com.kp.lanchat.repository;

import com.kp.lanchat.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    /** Репозиторий чатов (стандартные CRUD-методы от JpaRepository). */
}
