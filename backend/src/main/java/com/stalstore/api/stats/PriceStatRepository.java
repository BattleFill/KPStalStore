package com.stalstore.api.stats;

import com.stalstore.api.items.ItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PriceStatRepository extends JpaRepository<PriceStatEntity, Long> {
    List<PriceStatEntity> findByItemAndDayBetweenOrderByDayAsc(ItemEntity item, LocalDate from, LocalDate to);
}









