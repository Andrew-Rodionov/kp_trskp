package com.kp.lanchat.repository;

import com.kp.lanchat.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    /** Получить сообщения чата в порядке отправки (по возрастанию времени). */
    List<Message> findByChat_IdOrderBySentAtAsc(Long chatId);

    /** Поиск сообщений по ключевому слову (игнорировать регистр), исключая удалённые. */
    List<Message> findByChat_IdAndContentContainingIgnoreCaseAndDeletedAtIsNullOrderBySentAtAsc(Long chatId, String keyword);

    /** Фильтрация сообщений по временному интервалу (from..to), исключая удалённые. */
    List<Message> findByChat_IdAndSentAtBetweenAndDeletedAtIsNullOrderBySentAtAsc(Long chatId, LocalDateTime from, LocalDateTime to);

    /** Получить входящие сообщения для пометки прочитанными (исключая сообщения от самого пользователя). */
    List<Message> findByChat_IdAndSender_UsernameNotAndDeletedAtIsNull(Long chatId, String username);
}
