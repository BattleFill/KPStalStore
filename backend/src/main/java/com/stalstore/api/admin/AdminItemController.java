package com.stalstore.api.admin;

import com.stalstore.api.items.ItemEntity;
import com.stalstore.api.items.ItemRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/items")
public class AdminItemController {
    private final ItemRepository itemRepository;

    public AdminItemController(ItemRepository itemRepository) { this.itemRepository = itemRepository; }

    @GetMapping
    public List<ItemEntity> all() { return itemRepository.findAll(); }

    @PostMapping
    public ItemEntity create(@RequestBody ItemEntity item) { return itemRepository.save(item); }

    @PutMapping("/{id}")
    public ResponseEntity<ItemEntity> update(@PathVariable long id, @RequestBody ItemEntity body) {
        return itemRepository.findById(id)
                .map(e -> {
                    e.setName(body.getName());
                    e.setSlug(body.getSlug());
                    e.setCategory(body.getCategory());
                    e.setRarity(body.getRarity());
                    e.setDescription(body.getDescription());
                    e.setImageThumb(body.getImageThumb());
                    e.setImageMedium(body.getImageMedium());
                    return ResponseEntity.ok(itemRepository.save(e));
                }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        if (!itemRepository.existsById(id)) return ResponseEntity.notFound().build();
        itemRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}









