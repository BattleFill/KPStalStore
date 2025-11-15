package com.stalstore.api.items;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/item-categories")
public class ItemCategoryController {
    private final ItemCategoryOptionRepository repository;

    public ItemCategoryController(ItemCategoryOptionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ItemCategoryOptionEntity> list(@RequestParam(required = false) String category,
                                               @RequestParam(required = false) String rarity) {
        if (category != null && !category.isBlank()) {
            return repository.findByCategory(category);
        }
        if (rarity != null && !rarity.isBlank()) {
            return repository.findByRarity(rarity);
        }
        return repository.findAll();
    }
}

