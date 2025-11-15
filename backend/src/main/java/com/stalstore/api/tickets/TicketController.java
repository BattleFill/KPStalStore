package com.stalstore.api.tickets;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) { this.ticketService = ticketService; }

    @PostMapping
    public ResponseEntity<TicketDto> create(@RequestParam long authorId,
                                            @RequestBody Map<String, Object> body) {
        String type = String.valueOf(body.getOrDefault("type", "USER"));
        String description = String.valueOf(body.getOrDefault("description", ""));
        Long targetUserId = body.get("targetUserId") == null ? null : ((Number)body.get("targetUserId")).longValue();
        Long lotId = body.get("lotId") == null ? null : ((Number)body.get("lotId")).longValue();
        Long messageId = body.get("messageId") == null ? null : ((Number)body.get("messageId")).longValue();
        return ResponseEntity.ok(ticketService.create(authorId, type, description, targetUserId, lotId, messageId));
    }

    @GetMapping
    public Page<TicketDto> list(@RequestParam(required = false) String status,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "20") int size) {
        return ticketService.list(status, page, size);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketDto> get(@PathVariable long id) {
        TicketDto t = ticketService.get(id);
        return t == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(t);
    }

    @PostMapping("/{id}/status")
    public ResponseEntity<TicketDto> setStatus(@PathVariable long id, @RequestParam String status) {
        return ResponseEntity.ok(ticketService.setStatus(id, status));
    }
}








