package com.stalstore.api.notifications;

import com.stalstore.api.users.UserEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "subscriptions")
public class SubscriptionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Column(nullable = false)
    private String type; // ITEM_NEW, PRICE_BELOW, LOT_UPDATE

    private Long itemId;
    private Long lotId;
    private BigDecimal priceThreshold;
    private String channel = "INAPP"; // INAPP | EMAIL | PUSH

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public Long getId() { return id; }
    public UserEntity getUser() { return user; }
    public void setUser(UserEntity user) { this.user = user; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public Long getLotId() { return lotId; }
    public void setLotId(Long lotId) { this.lotId = lotId; }
    public BigDecimal getPriceThreshold() { return priceThreshold; }
    public void setPriceThreshold(BigDecimal priceThreshold) { this.priceThreshold = priceThreshold; }
    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}









