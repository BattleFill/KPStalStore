package com.stalstore.api.items;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class ItemService {
    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public Page<ItemEntity> search(String q, String category, String rarity, int page, int size) {
        int pageIndex = Math.max(page, 0);
        int pageSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(pageIndex, pageSize);
        String query = (q == null || q.isBlank()) ? null : q.toLowerCase(Locale.ROOT);
        String pattern = query == null ? null : "%" + query + "%";
        String cat = (category == null || category.isBlank()) ? null : category;
        String rar = (rarity == null || rarity.isBlank()) ? null : rarity;
        return itemRepository.search(pattern, cat, rar, pageable);
    }

    public ItemEntity getById(long id) {
        return itemRepository.findById(id).orElse(null);
    }
}






