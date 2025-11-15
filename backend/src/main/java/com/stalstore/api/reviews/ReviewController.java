package com.stalstore.api.reviews;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) { this.reviewService = reviewService; }

    @GetMapping("/users/{userId}")
    public List<ReviewDto> list(@PathVariable long userId) {
        return reviewService.listByUser(userId);
    }

    @PostMapping
    public ResponseEntity<ReviewDto> create(@RequestParam long authorId,
                                            @RequestParam long targetId,
                                            @RequestBody Map<String, Object> body) {
        int rating = ((Number)body.getOrDefault("rating", 5)).intValue();
        String comment = String.valueOf(body.getOrDefault("comment", ""));
        return ResponseEntity.ok(reviewService.create(authorId, targetId, rating, comment));
    }
}








