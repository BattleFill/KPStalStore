package com.stalstore.api.reviews;

import java.time.OffsetDateTime;

public record ReviewDto(
        Long id,
        int rating,
        String comment,
        OffsetDateTime createdAt,
        AuthorSummary author
) {
    public record AuthorSummary(
            Long id,
            String username,
            String avatarData
    ) {}
}
