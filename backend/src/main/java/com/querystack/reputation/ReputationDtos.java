package com.querystack.reputation;

import java.time.Instant;
import java.util.List;

public class ReputationDtos {

    public static class GamificationProgressDto {
        private int level;
        private String levelTitle;
        private int currentXp;
        private int nextLevelXp;
        private int xpInCurrentLevel;
        private int xpNeededForNextLevel;
        private double progressPercent;
        private int reputation;
        private int streakDays;
        private List<BadgeItemDto> badges;

        public GamificationProgressDto() {}

        public int getLevel() { return level; }
        public void setLevel(int level) { this.level = level; }
        public String getLevelTitle() { return levelTitle; }
        public void setLevelTitle(String levelTitle) { this.levelTitle = levelTitle; }
        public int getCurrentXp() { return currentXp; }
        public void setCurrentXp(int currentXp) { this.currentXp = currentXp; }
        public int getNextLevelXp() { return nextLevelXp; }
        public void setNextLevelXp(int nextLevelXp) { this.nextLevelXp = nextLevelXp; }
        public int getXpInCurrentLevel() { return xpInCurrentLevel; }
        public void setXpInCurrentLevel(int xpInCurrentLevel) { this.xpInCurrentLevel = xpInCurrentLevel; }
        public int getXpNeededForNextLevel() { return xpNeededForNextLevel; }
        public void setXpNeededForNextLevel(int xpNeededForNextLevel) { this.xpNeededForNextLevel = xpNeededForNextLevel; }
        public double getProgressPercent() { return progressPercent; }
        public void setProgressPercent(double progressPercent) { this.progressPercent = progressPercent; }
        public int getReputation() { return reputation; }
        public void setReputation(int reputation) { this.reputation = reputation; }
        public int getStreakDays() { return streakDays; }
        public void setStreakDays(int streakDays) { this.streakDays = streakDays; }
        public List<BadgeItemDto> getBadges() { return badges; }
        public void setBadges(List<BadgeItemDto> badges) { this.badges = badges; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private GamificationProgressDto p = new GamificationProgressDto();
            public Builder level(int level) { p.setLevel(level); return this; }
            public Builder levelTitle(String title) { p.setLevelTitle(title); return this; }
            public Builder currentXp(int xp) { p.setCurrentXp(xp); return this; }
            public Builder nextLevelXp(int xp) { p.setNextLevelXp(xp); return this; }
            public Builder xpInCurrentLevel(int xp) { p.setXpInCurrentLevel(xp); return this; }
            public Builder xpNeededForNextLevel(int xp) { p.setXpNeededForNextLevel(xp); return this; }
            public Builder progressPercent(double pct) { p.setProgressPercent(pct); return this; }
            public Builder reputation(int rep) { p.setReputation(rep); return this; }
            public Builder streakDays(int streak) { p.setStreakDays(streak); return this; }
            public Builder badges(List<BadgeItemDto> badges) { p.setBadges(badges); return this; }
            public GamificationProgressDto build() { return p; }
        }
    }

    public static class BadgeItemDto {
        private Long id;
        private String name;
        private String slug;
        private String description;
        private String icon;
        private String category;
        private Instant awardedAt;

        public BadgeItemDto() {}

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
        public Instant getAwardedAt() { return awardedAt; }
        public void setAwardedAt(Instant awardedAt) { this.awardedAt = awardedAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private BadgeItemDto b = new BadgeItemDto();
            public Builder id(Long id) { b.setId(id); return this; }
            public Builder name(String name) { b.setName(name); return this; }
            public Builder slug(String slug) { b.setSlug(slug); return this; }
            public Builder description(String description) { b.setDescription(description); return this; }
            public Builder icon(String icon) { b.setIcon(icon); return this; }
            public Builder category(String category) { b.setCategory(category); return this; }
            public Builder awardedAt(Instant awardedAt) { b.setAwardedAt(awardedAt); return this; }
            public BadgeItemDto build() { return b; }
        }
    }

    public static class ReputationTransactionDto {
        private Long id;
        private int amount;
        private String reason;
        private Instant createdAt;

        public ReputationTransactionDto() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public int getAmount() { return amount; }
        public void setAmount(int amount) { this.amount = amount; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private ReputationTransactionDto t = new ReputationTransactionDto();
            public Builder id(Long id) { t.setId(id); return this; }
            public Builder amount(int amount) { t.setAmount(amount); return this; }
            public Builder reason(String reason) { t.setReason(reason); return this; }
            public Builder createdAt(Instant createdAt) { t.setCreatedAt(createdAt); return this; }
            public ReputationTransactionDto build() { return t; }
        }
    }
}
