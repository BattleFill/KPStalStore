package com.stalstore.api.admin;

import com.stalstore.api.tickets.TicketDto;
import com.stalstore.api.tickets.TicketService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/tickets")
public class AdminTicketController {
    private final TicketService ticketService;

    public AdminTicketController(TicketService ticketService) { this.ticketService = ticketService; }

    @GetMapping
    public Page<TicketDto> list(@RequestParam(required = false) String status,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "20") int size) {
        return ticketService.list(status, page, size);
    }

    @PostMapping("/{id}/status")
    public ResponseEntity<TicketDto> setStatus(@PathVariable long id, @RequestParam String status) {
        return ResponseEntity.ok(ticketService.setStatus(id, status));
    }
}








