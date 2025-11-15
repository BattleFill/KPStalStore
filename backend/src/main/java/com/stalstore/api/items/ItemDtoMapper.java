package com.stalstore.api.items;

import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
public class ItemDtoMapper {
    private final Base64.Encoder encoder = Base64.getEncoder();

    public ItemDto toDto(ItemEntity entity) {
        if (entity == null) {
            return null;
        }
        return new ItemDto(
                entity.getId(),
                entity.getName(),
                entity.getSlug(),
                entity.getCategory(),
                entity.getRarity(),
                entity.getDescription(),
                encode(entity.getImageThumb()),
                encode(entity.getImageMedium())
        );
    }

    private String encode(byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        return encoder.encodeToString(data);
    }
}


