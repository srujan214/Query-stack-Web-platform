package com.querystack.community;

import com.querystack.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "communities")
public class Community {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "icon_url", length = 500)
    private String iconUrl;

    @Column(name = "banner_url", length = 500)
    private String bannerUrl;

    @Column(columnDefinition = "TEXT")
    private String rules;

    @Column(name = "member_count", nullable = false)
    private Integer memberCount = 0;

    @Column(name = "question_count", nullable = false)
    private Integer questionCount = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Community() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getIconUrl() { return iconUrl; }
    public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }
    public String getBannerUrl() { return bannerUrl; }
    public void setBannerUrl(String bannerUrl) { this.bannerUrl = bannerUrl; }
    public String getRules() { return rules; }
    public void setRules(String rules) { this.rules = rules; }
    public Integer getMemberCount() { return memberCount; }
    public void setMemberCount(Integer memberCount) { this.memberCount = memberCount; }
    public Integer getQuestionCount() { return questionCount; }
    public void setQuestionCount(Integer questionCount) { this.questionCount = questionCount; }
    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Community c = new Community();
        public Builder id(Long id) { c.setId(id); return this; }
        public Builder slug(String slug) { c.setSlug(slug); return this; }
        public Builder name(String name) { c.setName(name); return this; }
        public Builder description(String description) { c.setDescription(description); return this; }
        public Builder iconUrl(String iconUrl) { c.setIconUrl(iconUrl); return this; }
        public Builder bannerUrl(String bannerUrl) { c.setBannerUrl(bannerUrl); return this; }
        public Builder rules(String rules) { c.setRules(rules); return this; }
        public Builder memberCount(Integer count) { c.setMemberCount(count); return this; }
        public Builder questionCount(Integer count) { c.setQuestionCount(count); return this; }
        public Builder creator(User creator) { c.setCreator(creator); return this; }
        public Community build() { return c; }
    }
}
