package com.stalstore.api.admin;

import com.stalstore.api.items.ItemRepository;
import com.stalstore.api.lots.LotRepository;
import com.stalstore.api.users.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin/stats")
public class AdminStatsController {
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final LotRepository lotRepository;

    public AdminStatsController(UserRepository userRepository, ItemRepository itemRepository, LotRepository lotRepository) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.lotRepository = lotRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> counters() {
        return ResponseEntity.ok(Map.of(
                "users", userRepository.count(),
                "items", itemRepository.count(),
                "lots", lotRepository.count()
        ));
    }
}









