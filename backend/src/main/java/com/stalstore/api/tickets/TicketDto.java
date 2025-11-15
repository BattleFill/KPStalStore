package com.stalstore.api.tickets;

import java.time.OffsetDateTime;

public record TicketDto(
        long id,
        String type,
        String status,
        String description,
        Long targetUserId,
        Long lotId,
        Long messageId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        TicketAuthorDto author
) {
    public record TicketAuthorDto(
            long id,
            String username,
            String email
    ) {}
}

