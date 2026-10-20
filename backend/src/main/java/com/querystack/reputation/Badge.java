package com.querystack.reputation;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "badges")
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(nullable = false, length = 100)
    private String icon;

    @Column(nullable = false, length = 50)
    private String category; // BRONZE, SILVER, GOLD

    @Column(name = "xp_reward", nullable = false)
    private Integer xpReward = 50;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Badge() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getXpReward() { return xpReward; }
    public void setXpReward(Integer xpReward) { this.xpReward = xpReward; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Badge b = new Badge();
        public Builder id(Long id) { b.setId(id); return this; }
        public Builder name(String name) { b.setName(name); return this; }
        public Builder slug(String slug) { b.setSlug(slug); return this; }
        public Builder description(String description) { b.setDescription(description); return this; }
        public Builder icon(String icon) { b.setIcon(icon); return this; }
        public Builder category(String category) { b.setCategory(category); return this; }
        public Builder xpReward(Integer xpReward) { b.setXpReward(xpReward); return this; }
        public Badge build() { return b; }
    }
}
