package com.stalstore.api.items;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/items")
public class ItemController {
    private final ItemService itemService;
    private final ItemDtoMapper itemDtoMapper;

    public ItemController(ItemService itemService, ItemDtoMapper itemDtoMapper) {
        this.itemService = itemService;
        this.itemDtoMapper = itemDtoMapper;
    }

    @GetMapping
    public Page<ItemDto> list(@RequestParam(value = "q", required = false) String q,
                              @RequestParam(value = "category", required = false) String category,
                              @RequestParam(value = "rarity", required = false) String rarity,
                              @RequestParam(value = "page", defaultValue = "0") int page,
                              @RequestParam(value = "size", defaultValue = "20") int size) {
        return itemService.search(q, category, rarity, page, size)
                .map(itemDtoMapper::toDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemDto> get(@PathVariable long id) {
        ItemEntity item = itemService.getById(id);
        if (item == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(itemDtoMapper.toDto(item));
    }

    @GetMapping("/{id}/image/thumb")
    public ResponseEntity<byte[]> getThumb(@PathVariable long id) {
        ItemEntity item = itemService.getById(id);
        if (item == null || item.getImageThumb() == null) {
            return ResponseEntity.notFound().build();
        }
        return imageResponse(item.getImageThumb());
    }

    @GetMapping("/{id}/image/medium")
    public ResponseEntity<byte[]> getMedium(@PathVariable long id) {
        ItemEntity item = itemService.getById(id);
        if (item == null || item.getImageMedium() == null) {
            return ResponseEntity.notFound().build();
        }
        return imageResponse(item.getImageMedium());
    }

    private ResponseEntity<byte[]> imageResponse(byte[] data) {
        return ResponseEntity
                .ok()
                .header("Cache-Control", "max-age=3600, must-revalidate")
                .header("Content-Type", "image/png")
                .body(data);
    }
}









