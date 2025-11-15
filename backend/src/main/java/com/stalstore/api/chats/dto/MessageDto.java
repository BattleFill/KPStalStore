package com.stalstore.api.chats.dto;

import java.time.OffsetDateTime;

public record MessageDto(
        Long id,
        DialogDto dialog,
        ChatUserDto sender,
        String body,
        String imageData,
        OffsetDateTime createdAt
) {}

