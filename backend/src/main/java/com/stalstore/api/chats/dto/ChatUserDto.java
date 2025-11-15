package com.stalstore.api.chats.dto;

public record ChatUserDto(
        Long id,
        String username,
        String email,
        String role,
        String avatarData
) {}
