package com.stalstore.api.items;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "item_catalog")
public class ItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String rarity;

    @Column(columnDefinition = "text")
    private String description;

    @Column(columnDefinition = "bytea")
    private byte[] imageThumb;

    @Column(columnDefinition = "bytea")
    private byte[] imageMedium;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getRarity() { return rarity; }
    public void setRarity(String rarity) { this.rarity = rarity; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public byte[] getImageThumb() { return imageThumb; }
    public void setImageThumb(byte[] imageThumb) { this.imageThumb = imageThumb; }
    public byte[] getImageMedium() { return imageMedium; }
    public void setImageMedium(byte[] imageMedium) { this.imageMedium = imageMedium; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}






