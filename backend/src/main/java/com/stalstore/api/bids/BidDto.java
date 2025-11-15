package com.stalstore.api.bids;

import java.time.OffsetDateTime;

public record BidDto(
        Long id,
        Long lotId,
        Long bidderId,
        String bidderUsername,
        Double amount,
        String message,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
