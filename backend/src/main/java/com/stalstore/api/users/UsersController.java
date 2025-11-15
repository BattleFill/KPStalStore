package com.stalstore.api.users;

import com.stalstore.api.bids.BidRepository;
import com.stalstore.api.lots.LotRepository;
import com.stalstore.api.reviews.ReviewRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/users")
public class UsersController {
    private final UserRepository userRepository;
    private final LotRepository lotRepository;
    private final BidRepository bidRepository;
    private final ReviewRepository reviewRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UsersController(UserRepository userRepository,
                           LotRepository lotRepository,
                           BidRepository bidRepository,
                           ReviewRepository reviewRepository) {
        this.userRepository = userRepository;
        this.lotRepository = lotRepository;
        this.bidRepository = bidRepository;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileDto> currentProfile() {
        Long userId = resolveUserId(null);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return profile(userId);
    }

    @GetMapping("/{userId}/profile")
    public ResponseEntity<UserProfileDto> profile(@PathVariable long userId) {
        return userRepository.findById(userId)
                .map(this::toProfileDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/profile/stats")
    public ResponseEntity<UserStatsDto> currentStats() {
        Long userId = resolveUserId(null);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return stats(userId);
    }

    @GetMapping("/{userId}/stats")
    public ResponseEntity<UserStatsDto> stats(@PathVariable long userId) {
        return userRepository.findById(userId)
                .map(user -> ResponseEntity.ok(buildStats(user.getId())))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/profile/credentials")
    public ResponseEntity<UserProfileDto> updateCredentials(Authentication authentication,
                                                            @RequestBody UpdateCredentialsRequest request) {
        Long userId = resolveUserId(null);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (request == null || (isBlank(request.username) && isBlank(request.email)
                && isBlank(request.newPassword))) {
            return ResponseEntity.badRequest().build();
        }
        UserEntity user = userRepository.findById(userId).orElseThrow();

        try {
            if (!isBlank(request.username) && !Objects.equals(request.username, user.getUsername())) {
                userRepository.findByUsername(request.username)
                        .filter(existing -> !existing.getId().equals(user.getId()))
                        .ifPresent(existing -> {
                            throw new IllegalStateException("username_taken");
                        });
                user.setUsername(request.username.trim());
            }

            if (!isBlank(request.email) && !Objects.equals(request.email, user.getEmail())) {
                userRepository.findByEmail(request.email)
                        .filter(existing -> !existing.getId().equals(user.getId()))
                        .ifPresent(existing -> {
                            throw new IllegalStateException("email_taken");
                        });
                user.setEmail(request.email.trim());
            }

            if (!isBlank(request.newPassword)) {
                if (isBlank(request.currentPassword) || !passwordEncoder.matches(request.currentPassword, user.getPasswordHash())) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
                }
                user.setPasswordHash(passwordEncoder.encode(request.newPassword));
            }

            user.setUpdatedAt(OffsetDateTime.now());
            UserEntity saved = userRepository.save(user);
            return ResponseEntity.ok(toProfileDto(saved));
        } catch (IllegalStateException conflict) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PutMapping("/profile/avatar")
    public ResponseEntity<UserProfileDto> updateAvatar(@RequestBody UpdateAvatarRequest request) {
        Long userId = resolveUserId(null);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (request == null || isBlank(request.avatarData)) {
            return ResponseEntity.badRequest().build();
        }
        UserEntity user = userRepository.findById(userId).orElseThrow();
        user.setAvatarData(request.avatarData.trim());
        user.setUpdatedAt(OffsetDateTime.now());
        UserEntity saved = userRepository.save(user);
        return ResponseEntity.ok(toProfileDto(saved));
    }

    private UserProfileDto toProfileDto(UserEntity user) {
        long soldLots = lotRepository.countBySellerIdAndStatus(user.getId(), "SOLD");
        double ratingValue = resolveRating(user.getId());
        return new UserProfileDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getAvatarData(),
                ratingValue,
                (int) soldLots,
                0,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private UserStatsDto buildStats(long userId) {
        long activeLots = lotRepository.countBySellerIdAndStatus(userId, "ACTIVE");
        long soldLots = lotRepository.countBySellerIdAndStatus(userId, "SOLD");
        BigDecimal totalEarnings = lotRepository.sumSoldTotalBySeller(userId);
        BigDecimal totalSpent = bidRepository.sumAcceptedAmountByBidder(userId);
        return new UserStatsDto(
                (int) activeLots,
                (int) soldLots,
                0,
                0,
                totalEarnings == null ? BigDecimal.ZERO : totalEarnings,
                totalSpent == null ? BigDecimal.ZERO : totalSpent
        );
    }

    private Long resolveUserId(Long fallback) {
        if (fallback != null) {
            return fallback;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        try {
            return Long.parseLong(authentication.getPrincipal().toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private double resolveRating(long userId) {
        Double avg = reviewRepository.averageRatingByTarget(userId);
        if (avg == null) return 0d;
        return Math.round(avg * 10d) / 10d;
    }

    public record UserProfileDto(
            long id,
            String username,
            String email,
            String avatarData,
            double rating,
            int totalSales,
            int totalPurchases,
            OffsetDateTime joinedAt,
            OffsetDateTime lastActiveAt
    ) {}

    public record UserStatsDto(
            int activeLots,
            int soldLots,
            int totalBids,
            int acceptedBids,
            BigDecimal totalEarnings,
            BigDecimal totalSpent
    ) {}

    public static class UpdateCredentialsRequest {
        public String username;
        public String email;
        public String currentPassword;
        public String newPassword;
    }

    public static class UpdateAvatarRequest {
        public String avatarData;
    }
}
