package com.stalstore.api.stats;

import com.stalstore.api.items.ItemEntity;
import com.stalstore.api.items.ItemRepository;
import com.stalstore.api.lots.LotRepository;
import com.stalstore.api.users.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final ItemRepository itemRepository;
    private final PriceStatRepository priceStatRepository;
    private final UserRepository userRepository;
    private final LotRepository lotRepository;

    public StatsController(ItemRepository itemRepository, PriceStatRepository priceStatRepository, UserRepository userRepository, LotRepository lotRepository) {
        this.itemRepository = itemRepository;
        this.priceStatRepository = priceStatRepository;
        this.userRepository = userRepository;
        this.lotRepository = lotRepository;
    }

    @GetMapping("/item/{id}")
    public ResponseEntity<List<PriceStatEntity>> itemStats(@PathVariable long id,
                                                           @RequestParam(defaultValue = "7") int range) {
        ItemEntity item = itemRepository.findById(id).orElse(null);
        if (item == null) return ResponseEntity.notFound().build();
        int r = (range == 30 || range == 90) ? range : 7;
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(r);
        return ResponseEntity.ok(priceStatRepository.findByItemAndDayBetweenOrderByDayAsc(item, from, to));
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<Map<String, Object>> userStats(@PathVariable long id) {
        var userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) return ResponseEntity.notFound().build();
        Map<String, Object> res = new HashMap<>();
        res.put("userId", id);
        // Minimal placeholders; later add aggregates
        res.put("lotsCount", lotRepository.count());
        res.put("bidsCount", 0);
        return ResponseEntity.ok(res);
    }
}









