package com.stalstore.api.bids;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
public class BidController {
    private final BidService bidService;
    private final BidSseController bidSseController;

    public BidController(BidService bidService, BidSseController bidSseController) {
        this.bidService = bidService;
        this.bidSseController = bidSseController;
    }

    @GetMapping("/lots/{lotId}/bids")
    public ResponseEntity<Page<BidDto>> list(@PathVariable long lotId,
                                             @RequestParam(value = "page", defaultValue = "0") int page,
                                             @RequestParam(value = "size", defaultValue = "20") int size) {
        try {
            return ResponseEntity.ok(bidService.list(lotId, page, size).map(this::toDto));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping("/lots/{lotId}/bids")
    public ResponseEntity<BidDto> place(Authentication authentication,
                                        @PathVariable long lotId,
                                        @RequestBody PlaceBidRequest request) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (request == null || request.amount == null) {
            return ResponseEntity.badRequest().build();
        }
        try {
            BidDto dto = toDto(bidService.place(lotId, userId, request.amount, request.message));
            bidSseController.emitBid(lotId, dto);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/bids/{bidId}/accept")
    public ResponseEntity<BidDto> accept(Authentication authentication, @PathVariable long bidId) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            return ResponseEntity.ok(toDto(bidService.accept(bidId, userId)));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/bids/{bidId}/reject")
    public ResponseEntity<BidDto> reject(Authentication authentication, @PathVariable long bidId) {
        Long userId = resolveUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            return ResponseEntity.ok(toDto(bidService.reject(bidId, userId)));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    private BidDto toDto(BidEntity entity) {
        if (entity == null) {
            return null;
        }
        var bidder = entity.getBidder();
        return new BidDto(
                entity.getId(),
                entity.getLot() != null ? entity.getLot().getId() : null,
                bidder != null ? bidder.getId() : null,
                bidder != null ? bidder.getUsername() : null,
                entity.getAmount() != null ? entity.getAmount().doubleValue() : null,
                entity.getMessage(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private Long resolveUserId(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        try {
            return Long.parseLong(authentication.getPrincipal().toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static class PlaceBidRequest {
        public BigDecimal amount;
        public String message;
    }
}
