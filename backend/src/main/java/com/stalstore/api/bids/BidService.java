package com.stalstore.api.bids;

import com.stalstore.api.lots.LotEntity;
import com.stalstore.api.lots.LotRepository;
import com.stalstore.api.users.UserEntity;
import com.stalstore.api.users.UserRepository;
import com.stalstore.api.notifications.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.Map;

@Service
public class BidService {
    private final BidRepository bidRepository;
    private final LotRepository lotRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public BidService(BidRepository bidRepository, LotRepository lotRepository, UserRepository userRepository, NotificationService notificationService) {
        this.bidRepository = bidRepository;
        this.lotRepository = lotRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public Page<BidEntity> list(long lotId, int page, int size) {
        LotEntity lot = lotRepository.findById(lotId).orElseThrow(() -> new IllegalArgumentException("lot_not_found"));
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100));
        return bidRepository.findByLotOrderByCreatedAtDesc(lot, pageable);
    }

    public BidEntity place(long lotId, long userId, BigDecimal amount, String message) {
        LotEntity lot = lotRepository.findById(lotId).orElseThrow(() -> new IllegalArgumentException("lot_not_found"));
        if (!"ACTIVE".equalsIgnoreCase(lot.getStatus())) {
            throw new IllegalStateException("lot_not_active");
        }
        if (lot.getSeller() != null && lot.getSeller().getId() != null && lot.getSeller().getId().equals(userId)) {
            throw new IllegalStateException("cannot_bid_own_lot");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount_invalid");
        }
        BigDecimal normalized = amount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal minAllowed = determineMinBid(lot);
        if (normalized.compareTo(minAllowed) <= 0) {
            throw new IllegalStateException("amount_too_low");
        }
        UserEntity bidder = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("bidder_not_found"));
        BidEntity bid = new BidEntity();
        bid.setLot(lot);
        bid.setBidder(bidder);
        bid.setAmount(normalized);
        bid.setMessage(message);
        bid.setStatus("ACTIVE");
        BidEntity saved = bidRepository.save(bid);
        lot.setUpdatedAt(OffsetDateTime.now());
        lotRepository.save(lot);
        notificationService.enqueue(lot.getSeller(), "BID_PLACED", Map.of(
                "lotId", lot.getId(),
                "amount", normalized,
                "bidId", saved.getId()
        ));
        return saved;
    }

    public BidEntity accept(long bidId, long sellerId) {
        BidEntity bid = bidRepository.findByIdAndLotSellerId(bidId, sellerId)
                .orElseThrow(() -> new IllegalArgumentException("bid_not_found"));
        if (!"ACTIVE".equalsIgnoreCase(bid.getStatus())) {
            throw new IllegalStateException("bid_not_active");
        }
        bid.setStatus("ACCEPTED");
        BidEntity saved = bidRepository.save(bid);
        LotEntity lot = bid.getLot();
        if (lot != null) {
            lot.setStatus("SOLD");
            lot.setReservedUntil(null);
            lot.setUpdatedAt(OffsetDateTime.now());
            lotRepository.save(lot);
        }
        notificationService.enqueue(bid.getBidder(), "BID_ACCEPTED", Map.of(
                "lotId", bid.getLot().getId(),
                "bidId", saved.getId(),
                "amount", saved.getAmount()
        ));
        return saved;
    }

    public BidEntity reject(long bidId, long sellerId) {
        BidEntity bid = bidRepository.findByIdAndLotSellerId(bidId, sellerId)
                .orElseThrow(() -> new IllegalArgumentException("bid_not_found"));
        if (!"ACTIVE".equalsIgnoreCase(bid.getStatus())) {
            throw new IllegalStateException("lot_not_active");
        }
        bid.setStatus("REJECTED");
        BidEntity saved = bidRepository.save(bid);
        notificationService.enqueue(bid.getBidder(), "BID_REJECTED", Map.of(
                "lotId", bid.getLot().getId(),
                "bidId", saved.getId()
        ));
        return saved;
    }

    private BigDecimal determineMinBid(LotEntity lot) {
        BigDecimal base = lot.getPriceFixed() != null ? lot.getPriceFixed() : BigDecimal.ZERO;
        return bidRepository.findFirstByLotOrderByAmountDesc(lot)
                .map(BidEntity::getAmount)
                .orElse(base);
    }
}
