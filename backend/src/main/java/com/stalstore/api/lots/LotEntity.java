package com.stalstore.api.lots;

import com.stalstore.api.items.ItemEntity;
import com.stalstore.api.users.UserEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lots")
public class LotEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_user_id")
    private UserEntity seller;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "item_id")
    private ItemEntity item;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    private BigDecimal priceFixed;
    private boolean isAuction = true;
    private BigDecimal minPrice;
    private BigDecimal bidStep = BigDecimal.ONE;

    @Column(nullable = false)
    private String status = "ACTIVE";

    private OffsetDateTime reservedUntil;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @Column(name = "image_data", columnDefinition = "text")
    private String imageData;

    public Long getId() { return id; }
    public UserEntity getSeller() { return seller; }
    public void setSeller(UserEntity seller) { this.seller = seller; }
    public ItemEntity getItem() { return item; }
    public void setItem(ItemEntity item) { this.item = item; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPriceFixed() { return priceFixed; }
    public void setPriceFixed(BigDecimal priceFixed) { this.priceFixed = priceFixed; }
    public boolean isAuction() { return isAuction; }
    public void setAuction(boolean auction) { isAuction = auction; }
    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
    public BigDecimal getBidStep() { return bidStep; }
    public void setBidStep(BigDecimal bidStep) { this.bidStep = bidStep; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public OffsetDateTime getReservedUntil() { return reservedUntil; }
    public void setReservedUntil(OffsetDateTime reservedUntil) { this.reservedUntil = reservedUntil; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getImageData() { return imageData; }
    public void setImageData(String imageData) { this.imageData = imageData; }
}








