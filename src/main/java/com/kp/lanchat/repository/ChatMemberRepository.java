package com.kp.lanchat.repository;

import com.kp.lanchat.entity.ChatMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMemberRepository extends JpaRepository<ChatMember, Long> {
    /** Найти все записи участия данного пользователя. */
    List<ChatMember> findByUser_Id(Long userId);

    /** Найти всех участников конкретного чата. */
    List<ChatMember> findByChat_Id(Long chatId);

    /** Проверить, является ли пользователь участником чата (по username). */
    boolean existsByChat_IdAndUser_Username(Long chatId, String username);
}
