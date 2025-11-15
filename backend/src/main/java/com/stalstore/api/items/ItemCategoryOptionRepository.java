package com.stalstore.api.items;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemCategoryOptionRepository extends JpaRepository<ItemCategoryOptionEntity, Long> {
    List<ItemCategoryOptionEntity> findByCategory(String category);
    List<ItemCategoryOptionEntity> findByRarity(String rarity);
}

