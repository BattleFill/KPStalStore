package com.stalstore.api.chats.dto;

import java.time.OffsetDateTime;

public record DialogDto(
        Long id,
        ChatUserDto userA,
        ChatUserDto userB,
        String lastMessage,
        Integer unreadCount,
        String lotTitle,
        OffsetDateTime lastMessageAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}

