package com.kp.lanchat.dto.chat;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChatMemberInfoResponse {
    /** ID участника чата. */
    private Long id;

    /** Логин пользователя. */
    private String username;

    /** Отображаемое имя (ник). */
    private String displayName;

    /** Дополнительный короткий тег/метка пользователя. */
    private String tag;

    /** URL до аватара пользователя (локальный путь или публичный). */
    private String avatarUrl;

    /** Последний известный IP-адрес клиента (если собирается). */
    private String lastKnownIp;
}
