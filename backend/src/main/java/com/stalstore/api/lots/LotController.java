package com.stalstore.api.lots;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/lots")
public class LotController {
    private final LotService lotService;
    private final LotDtoMapper lotDtoMapper;

    public LotController(LotService lotService, LotDtoMapper lotDtoMapper) {
        this.lotService = lotService;
        this.lotDtoMapper = lotDtoMapper;
    }

    @GetMapping
    public Page<LotSummaryDto> list(@RequestParam(value = "status", required = false) String status,
                                    @RequestParam(value = "itemId", required = false) Long itemId,
                                    @RequestParam(value = "page", defaultValue = "0") int page,
                                    @RequestParam(value = "size", defaultValue = "20") int size) {
        return lotService.list(status, itemId, page, size).map(lotDtoMapper::toDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LotSummaryDto> get(@PathVariable long id) {
        LotEntity lot = lotService.get(id);
        return lot == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(lotDtoMapper.toDto(lot));
    }

    @PostMapping
    public ResponseEntity<LotSummaryDto> create(Authentication authentication,
                                                @RequestBody CreateLotRequest request) {
        Long sellerId = resolveUserId(authentication);
        if (sellerId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        LotEntity payload = new LotEntity();
        payload.setTitle(request.title);
        payload.setDescription(request.description);
        payload.setImageData(request.imageData);
        if (request.price != null) {
            payload.setPriceFixed(BigDecimal.valueOf(request.price));
        }
        return ResponseEntity.ok(lotDtoMapper.toDto(lotService.create(sellerId, request.itemId, payload)));
    }

    @GetMapping("/mine")
    public ResponseEntity<Page<LotSummaryDto>> mine(Authentication authentication,
                                                    @RequestParam(value = "status", required = false) String status,
                                                    @RequestParam(value = "page", defaultValue = "0") int page,
                                                    @RequestParam(value = "size", defaultValue = "20") int size) {
        Long sellerId = resolveUserId(authentication);
        if (sellerId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(lotService.listForSeller(sellerId, status, page, size).map(lotDtoMapper::toDto));
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<LotSummaryDto> reserve(@PathVariable long id,
                                                 @RequestParam(defaultValue = "12") int hours) {
        return ResponseEntity.ok(lotDtoMapper.toDto(lotService.reserve(id, hours)));
    }

    @PostMapping("/{id}/sold")
    public ResponseEntity<LotSummaryDto> sold(@PathVariable long id) {
        return ResponseEntity.ok(lotDtoMapper.toDto(lotService.sold(id)));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<LotSummaryDto> cancel(@PathVariable long id) {
        return ResponseEntity.ok(lotDtoMapper.toDto(lotService.cancel(id)));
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

    public static class CreateLotRequest {
        public long itemId;
        public String title;
        public String description;
        public Double price;
        public String imageData;
    }

}
