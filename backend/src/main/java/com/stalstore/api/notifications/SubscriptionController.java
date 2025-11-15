package com.stalstore.api.notifications;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {
    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping
    public List<SubscriptionEntity> list(@RequestParam long userId) {
        return subscriptionService.list(userId);
    }

    @PostMapping
    public ResponseEntity<SubscriptionEntity> create(@RequestParam long userId,
                                                     @RequestBody Map<String, Object> body) {
        String type = String.valueOf(body.getOrDefault("type", "LOT_UPDATE"));
        String channel = String.valueOf(body.getOrDefault("channel", "INAPP"));
        Long itemId = body.get("itemId") == null ? null : ((Number)body.get("itemId")).longValue();
        Long lotId = body.get("lotId") == null ? null : ((Number)body.get("lotId")).longValue();
        BigDecimal priceThreshold = body.get("priceThreshold") == null ? null : new BigDecimal(String.valueOf(body.get("priceThreshold")));
        return ResponseEntity.ok(subscriptionService.create(userId, type, channel, itemId, lotId, priceThreshold));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        subscriptionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}









