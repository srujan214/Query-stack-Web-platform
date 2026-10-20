package com.querystack.user;

import java.time.Instant;
import java.util.List;

public class UserDtos {

    public static class UserSummaryDto {
        private Long id;
        private String username;
        private String fullName;
        private String avatarUrl;
        private Integer reputation;
        private Integer level;
        private String role;

        public UserSummaryDto() {}
        public UserSummaryDto(Long id, String username, String fullName, String avatarUrl, Integer reputation, Integer level, String role) {
            this.id = id;
            this.username = username;
            this.fullName = fullName;
            this.avatarUrl = avatarUrl;
            this.reputation = reputation;
            this.level = level;
            this.role = role;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getAvatarUrl() { return avatarUrl; }
        public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
        public Integer getReputation() { return reputation; }
        public void setReputation(Integer reputation) { this.reputation = reputation; }
        public Integer getLevel() { return level; }
        public void setLevel(Integer level) { this.level = level; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private Long id;
            private String username;
            private String fullName;
            private String avatarUrl;
            private Integer reputation;
            private Integer level;
            private String role;

            public Builder id(Long id) { this.id = id; return this; }
            public Builder username(String username) { this.username = username; return this; }
            public Builder fullName(String fullName) { this.fullName = fullName; return this; }
            public Builder avatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; return this; }
            public Builder reputation(Integer reputation) { this.reputation = reputation; return this; }
            public Builder level(Integer level) { this.level = level; return this; }
            public Builder role(String role) { this.role = role; return this; }
            public UserSummaryDto build() {
                return new UserSummaryDto(id, username, fullName, avatarUrl, reputation, level, role);
            }
        }
    }

    public static class UserProfileResponse {
        private Long id;
        private String username;
        private String email;
        private String fullName;
        private String avatarUrl;
        private String bio;
        private Integer reputation;
        private Integer xp;
        private Integer level;
        private String role;
        private Boolean emailVerified;
        private Integer streakCount;
        private Instant createdAt;
        private long questionCount;
        private long answerCount;
        private long badgeCount;
        private List<String> badges;

        public UserProfileResponse() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getAvatarUrl() { return avatarUrl; }
        public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
        public String getBio() { return bio; }
        public void setBio(String bio) { this.bio = bio; }
        public Integer getReputation() { return reputation; }
        public void setReputation(Integer reputation) { this.reputation = reputation; }
        public Integer getXp() { return xp; }
        public void setXp(Integer xp) { this.xp = xp; }
        public Integer getLevel() { return level; }
        public void setLevel(Integer level) { this.level = level; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public Boolean getEmailVerified() { return emailVerified; }
        public void setEmailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; }
        public Integer getStreakCount() { return streakCount; }
        public void setStreakCount(Integer streakCount) { this.streakCount = streakCount; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
        public long getQuestionCount() { return questionCount; }
        public void setQuestionCount(long questionCount) { this.questionCount = questionCount; }
        public long getAnswerCount() { return answerCount; }
        public void setAnswerCount(long answerCount) { this.answerCount = answerCount; }
        public long getBadgeCount() { return badgeCount; }
        public void setBadgeCount(long badgeCount) { this.badgeCount = badgeCount; }
        public List<String> getBadges() { return badges; }
        public void setBadges(List<String> badges) { this.badges = badges; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private UserProfileResponse r = new UserProfileResponse();
            public Builder id(Long id) { r.setId(id); return this; }
            public Builder username(String username) { r.setUsername(username); return this; }
            public Builder email(String email) { r.setEmail(email); return this; }
            public Builder fullName(String fullName) { r.setFullName(fullName); return this; }
            public Builder avatarUrl(String avatarUrl) { r.setAvatarUrl(avatarUrl); return this; }
            public Builder bio(String bio) { r.setBio(bio); return this; }
            public Builder reputation(Integer reputation) { r.setReputation(reputation); return this; }
            public Builder xp(Integer xp) { r.setXp(xp); return this; }
            public Builder level(Integer level) { r.setLevel(level); return this; }
            public Builder role(String role) { r.setRole(role); return this; }
            public Builder emailVerified(Boolean emailVerified) { r.setEmailVerified(emailVerified); return this; }
            public Builder streakCount(Integer streakCount) { r.setStreakCount(streakCount); return this; }
            public Builder createdAt(Instant createdAt) { r.setCreatedAt(createdAt); return this; }
            public Builder questionCount(long count) { r.setQuestionCount(count); return this; }
            public Builder answerCount(long count) { r.setAnswerCount(count); return this; }
            public Builder badgeCount(long count) { r.setBadgeCount(count); return this; }
            public Builder badges(List<String> badges) { r.setBadges(badges); return this; }
            public UserProfileResponse build() { return r; }
        }
    }

    public static class UserUpdateRequest {
        private String fullName;
        private String bio;
        private String avatarUrl;

        public UserUpdateRequest() {}
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getBio() { return bio; }
        public void setBio(String bio) { this.bio = bio; }
        public String getAvatarUrl() { return avatarUrl; }
        public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    }

    public static class LeaderboardUserDto {
        private int rank;
        private Long id;
        private String username;
        private String fullName;
        private String avatarUrl;
        private Integer reputation;
        private Integer xp;
        private Integer level;
        private String topBadge;

        public LeaderboardUserDto() {}
        public int getRank() { return rank; }
        public void setRank(int rank) { this.rank = rank; }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getAvatarUrl() { return avatarUrl; }
        public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
        public Integer getReputation() { return reputation; }
        public void setReputation(Integer reputation) { this.reputation = reputation; }
        public Integer getXp() { return xp; }
        public void setXp(Integer xp) { this.xp = xp; }
        public Integer getLevel() { return level; }
        public void setLevel(Integer level) { this.level = level; }
        public String getTopBadge() { return topBadge; }
        public void setTopBadge(String topBadge) { this.topBadge = topBadge; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private LeaderboardUserDto d = new LeaderboardUserDto();
            public Builder rank(int rank) { d.setRank(rank); return this; }
            public Builder id(Long id) { d.setId(id); return this; }
            public Builder username(String username) { d.setUsername(username); return this; }
            public Builder fullName(String fullName) { d.setFullName(fullName); return this; }
            public Builder avatarUrl(String avatarUrl) { d.setAvatarUrl(avatarUrl); return this; }
            public Builder reputation(Integer reputation) { d.setReputation(reputation); return this; }
            public Builder xp(Integer xp) { d.setXp(xp); return this; }
            public Builder level(Integer level) { d.setLevel(level); return this; }
            public Builder topBadge(String topBadge) { d.setTopBadge(topBadge); return this; }
            public LeaderboardUserDto build() { return d; }
        }
    }
}
