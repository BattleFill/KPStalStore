package com.stalstore.api.lots;

import com.stalstore.api.items.ItemEntity;
import com.stalstore.api.items.ItemRepository;
import com.stalstore.api.notifications.NotificationService;
import com.stalstore.api.users.UserEntity;
import com.stalstore.api.users.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class LotService {
    private final LotRepository lotRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public LotService(LotRepository lotRepository, ItemRepository itemRepository, UserRepository userRepository, NotificationService notificationService) {
        this.lotRepository = lotRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public Page<LotEntity> list(String status, Long itemId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0,page), Math.min(Math.max(1,size),100));
        String st = (status == null || status.isBlank()) ? null : status;
        return lotRepository.search(st, itemId, pageable);
    }

    public Page<LotEntity> listForSeller(long sellerId, String status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0,page), Math.min(Math.max(1,size),100));
        String st = (status == null || status.isBlank()) ? null : status;
        return lotRepository.searchBySeller(sellerId, st, pageable);
    }

    public LotEntity create(long sellerId, long itemId, LotEntity body) {
        UserEntity seller = userRepository.findById(sellerId).orElseThrow();
        ItemEntity item = itemRepository.findById(itemId).orElseThrow();
        body.setSeller(seller);
        body.setItem(item);
        body.setStatus("ACTIVE");
        body.setCreatedAt(OffsetDateTime.now());
        body.setUpdatedAt(OffsetDateTime.now());
        return lotRepository.save(body);
    }

    public LotEntity get(long id) { return lotRepository.findById(id).orElse(null); }

    public LotEntity reserve(long id, int hours) {
        LotEntity lot = lotRepository.findById(id).orElseThrow();
        lot.setStatus("RESERVED");
        lot.setReservedUntil(OffsetDateTime.now().plusHours(Math.max(1, hours)));
        lot.setUpdatedAt(OffsetDateTime.now());
        LotEntity saved = lotRepository.save(lot);
        notificationService.enqueue(lot.getSeller(), "LOT_RESERVED", java.util.Map.of(
                "lotId", lot.getId(),
                "reservedUntil", lot.getReservedUntil()
        ));
        return saved;
    }

    public LotEntity sold(long id) {
        LotEntity lot = lotRepository.findById(id).orElseThrow();
        lot.setStatus("SOLD");
        lot.setReservedUntil(null);
        lot.setUpdatedAt(OffsetDateTime.now());
        LotEntity saved = lotRepository.save(lot);
        notificationService.enqueue(lot.getSeller(), "LOT_SOLD", java.util.Map.of(
                "lotId", lot.getId()
        ));
        return saved;
    }

    public LotEntity cancel(long id) {
        LotEntity lot = lotRepository.findById(id).orElseThrow();
        lot.setStatus("CANCELLED");
        lot.setReservedUntil(null);
        lot.setUpdatedAt(OffsetDateTime.now());
        LotEntity saved = lotRepository.save(lot);
        notificationService.enqueue(lot.getSeller(), "LOT_CANCELLED", java.util.Map.of(
                "lotId", lot.getId()
        ));
        return saved;
    }
}
