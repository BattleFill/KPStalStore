package com.stalstore.api.admin;

import com.stalstore.api.items.ItemCategoryOptionEntity;
import com.stalstore.api.items.ItemCategoryOptionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/item-categories")
public class AdminItemCategoryController {
    private final ItemCategoryOptionRepository repository;

    public AdminItemCategoryController(ItemCategoryOptionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ItemCategoryOptionEntity> list() {
        return repository.findAll();
    }

    @PostMapping
    public ItemCategoryOptionEntity create(@RequestBody ItemCategoryOptionEntity body) {
        ItemCategoryOptionEntity entity = new ItemCategoryOptionEntity();
        entity.setLabel(body.getLabel());
        entity.setCode(body.getCode());
        entity.setCategory(body.getCategory());
        entity.setRarity(body.getRarity());
        entity.setDescription(body.getDescription());
        return repository.save(entity);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemCategoryOptionEntity> update(@PathVariable long id,
                                                           @RequestBody ItemCategoryOptionEntity body) {
        return repository.findById(id)
                .map(entity -> {
                    entity.setLabel(body.getLabel());
                    entity.setCode(body.getCode());
                    entity.setCategory(body.getCategory());
                    entity.setRarity(body.getRarity());
                    entity.setDescription(body.getDescription());
                    return ResponseEntity.ok(repository.save(entity));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

