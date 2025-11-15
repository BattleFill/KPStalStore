package com.stalstore.api.items;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<ItemEntity, Long> {

    @Query("select i from ItemEntity i where (:pattern is null or lower(i.name) like :pattern) " +
            "and (:category is null or i.category = :category) and (:rarity is null or i.rarity = :rarity)")
    Page<ItemEntity> search(@Param("pattern") String pattern,
                            @Param("category") String category,
                            @Param("rarity") String rarity,
                            Pageable pageable);
}







