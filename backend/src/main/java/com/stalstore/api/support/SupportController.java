package com.stalstore.api.support;

import com.stalstore.api.lots.LotDtoMapper;
import com.stalstore.api.lots.LotEntity;
import com.stalstore.api.lots.LotRepository;
import com.stalstore.api.lots.LotService;
import com.stalstore.api.lots.LotSummaryDto;
import com.stalstore.api.tickets.TicketDto;
import com.stalstore.api.tickets.TicketService;
import com.stalstore.api.users.UserEntity;
import com.stalstore.api.users.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/support")
public class SupportController {
    private final UserRepository userRepository;
    private final LotRepository lotRepository;
    private final LotService lotService;
    private final LotDtoMapper lotDtoMapper;
    private final TicketService ticketService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public SupportController(UserRepository userRepository,
                             LotRepository lotRepository,
                             LotService lotService,
                             LotDtoMapper lotDtoMapper,
                             TicketService ticketService) {
        this.userRepository = userRepository;
        this.lotRepository = lotRepository;
        this.lotService = lotService;
        this.lotDtoMapper = lotDtoMapper;
        this.ticketService = ticketService;
    }

    @GetMapping("/users")
    public Page<SupportUserDto> users(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100));
        return userRepository.findAll(pageable).map(SupportController::toUserDto);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<SupportUserDto> updateUser(@PathVariable long id,
                                                     @RequestBody UpdateUserRequest request) {
        return userRepository.findById(id)
                .map(user -> {
                    if (request.username != null && !request.username.isBlank()) {
                        user.setUsername(request.username.trim());
                    }
                    if (request.email != null && !request.email.isBlank()) {
                        user.setEmail(request.email.trim().toLowerCase());
                    }
                    if (request.role != null && !request.role.isBlank()) {
                        user.setRole(request.role.trim());
                    }
                    user.setUpdatedAt(OffsetDateTime.now());
                    return ResponseEntity.ok(toUserDto(userRepository.save(user)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/users/{id}/password")
    public ResponseEntity<Void> resetPassword(@PathVariable long id,
                                              @RequestBody ResetPasswordRequest request) {
        UserEntity user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        String raw = request == null ? null : request.newPassword;
        if (raw == null || raw.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        user.setPasswordHash(passwordEncoder.encode(raw));
        user.setUpdatedAt(OffsetDateTime.now());
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/lots")
    public Page<LotSummaryDto> lots(@RequestParam(required = false) Long sellerId,
                                    @RequestParam(required = false) String status,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100));
        String st = status == null || status.isBlank() ? null : status;
        Page<LotEntity> data;
        if (sellerId != null) {
            data = lotRepository.searchBySeller(sellerId, st, pageable);
        } else {
            data = lotRepository.search(st, null, pageable);
        }
        return data.map(lotDtoMapper::toDto);
    }

    @PostMapping("/lots/{id}/status")
    public ResponseEntity<LotSummaryDto> updateLotStatus(@PathVariable long id,
                                                         @RequestParam String status) {
        return switch (status.toUpperCase()) {
            case "RESERVED" -> ResponseEntity.ok(lotDtoMapper.toDto(lotService.reserve(id, 12)));
            case "SOLD" -> ResponseEntity.ok(lotDtoMapper.toDto(lotService.sold(id)));
            case "CANCELLED", "CANCELED" -> ResponseEntity.ok(lotDtoMapper.toDto(lotService.cancel(id)));
            default -> ResponseEntity.badRequest().build();
        };
    }

    @GetMapping("/tickets")
    public Page<TicketDto> tickets(@RequestParam(required = false) String status,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "20") int size) {
        return ticketService.list(status, page, size);
    }

    @PostMapping("/tickets/{id}/status")
    public ResponseEntity<TicketDto> setTicketStatus(@PathVariable long id,
                                                        @RequestParam String status) {
        return ResponseEntity.ok(ticketService.setStatus(id, status));
    }

    private static SupportUserDto toUserDto(UserEntity user) {
        return new SupportUserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public record SupportUserDto(
            long id,
            String username,
            String email,
            String role,
            boolean enabled,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {}

    public static class UpdateUserRequest {
        public String username;
        public String email;
        public String role;
    }

    public static class ResetPasswordRequest {
        public String newPassword;
    }
}
