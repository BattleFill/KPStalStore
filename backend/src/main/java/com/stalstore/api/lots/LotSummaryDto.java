package com.stalstore.api.lots;

import java.time.OffsetDateTime;

public record LotSummaryDto(
        Long id,
        Long itemId,
        Long sellerId,
        String sellerUsername,
        String title,
        String description,
        Double price,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime reservedUntil,
        String imageData,
        Double maxBidAmount,
        String itemName
) {}
