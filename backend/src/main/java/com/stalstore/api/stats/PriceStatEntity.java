package com.stalstore.api.stats;

import com.stalstore.api.items.ItemEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "price_stats_daily")
public class PriceStatEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private ItemEntity item;

    @Column(nullable = false)
    private LocalDate day;

    @Column(nullable = false)
    private BigDecimal minPrice;
    @Column(nullable = false)
    private BigDecimal avgPrice;
    @Column(nullable = false)
    private BigDecimal maxPrice;
    @Column(nullable = false)
    private int volume;

    public Long getId() { return id; }
    public ItemEntity getItem() { return item; }
    public void setItem(ItemEntity item) { this.item = item; }
    public LocalDate getDay() { return day; }
    public void setDay(LocalDate day) { this.day = day; }
    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
    public BigDecimal getAvgPrice() { return avgPrice; }
    public void setAvgPrice(BigDecimal avgPrice) { this.avgPrice = avgPrice; }
    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }
    public int getVolume() { return volume; }
    public void setVolume(int volume) { this.volume = volume; }
}









