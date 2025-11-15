package com.stalstore.api.lots;

import com.stalstore.api.items.ItemEntity;
import com.stalstore.api.bids.BidRepository;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
public class LotDtoMapper {
    private final BidRepository bidRepository;
    private final Base64.Encoder encoder = Base64.getEncoder();

    public LotDtoMapper(BidRepository bidRepository) {
        this.bidRepository = bidRepository;
    }

    public LotSummaryDto toDto(LotEntity entity) {
        if (entity == null) {
            return null;
        }
        ItemEntity item = entity.getItem();
        var seller = entity.getSeller();
        Double price = entity.getPriceFixed() != null ? entity.getPriceFixed().doubleValue() : 0d;
        Double maxBid = bidRepository.findFirstByLotOrderByAmountDesc(entity)
                .map(b -> b.getAmount() != null ? b.getAmount().doubleValue() : null)
                .orElse(null);
        return new LotSummaryDto(
                entity.getId(),
                item != null ? item.getId() : null,
                seller != null ? seller.getId() : null,
                seller != null ? seller.getUsername() : null,
                entity.getTitle(),
                entity.getDescription(),
                price,
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getReservedUntil(),
                resolveImage(entity),
                maxBid,
                item != null ? item.getName() : null
        );
    }

    private String resolveImage(LotEntity entity) {
        if (entity.getImageData() != null && !entity.getImageData().isBlank()) {
            return entity.getImageData();
        }
        ItemEntity item = entity.getItem();
        if (item == null || item.getImageThumb() == null) {
            return null;
        }
        return encoder.encodeToString(item.getImageThumb());
    }
}
