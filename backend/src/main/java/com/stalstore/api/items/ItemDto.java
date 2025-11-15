package com.stalstore.api.items;

public record ItemDto(
        Long id,
        String name,
        String slug,
        String category,
        String rarity,
        String description,
        String imageThumb,
        String imageMedium
) {}


