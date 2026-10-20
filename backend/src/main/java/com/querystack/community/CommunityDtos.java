package com.querystack.community;

import com.querystack.user.UserDtos.UserSummaryDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class CommunityDtos {

    public static class CommunityResponse {
        private Long id;
        private String slug;
        private String name;
        private String description;
        private String iconUrl;
        private String bannerUrl;
        private String rules;
        private Integer memberCount;
        private Integer questionCount;
        private UserSummaryDto creator;
        private boolean isMember;
        private String userRole;
        private Instant createdAt;

        public CommunityResponse() {}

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
        public UserSummaryDto getCreator() { return creator; }
        public void setCreator(UserSummaryDto creator) { this.creator = creator; }
        public boolean isMember() { return isMember; }
        public void setMember(boolean isMember) { this.isMember = isMember; }
        public String getUserRole() { return userRole; }
        public void setUserRole(String userRole) { this.userRole = userRole; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private CommunityResponse r = new CommunityResponse();
            public Builder id(Long id) { r.setId(id); return this; }
            public Builder slug(String slug) { r.setSlug(slug); return this; }
            public Builder name(String name) { r.setName(name); return this; }
            public Builder description(String description) { r.setDescription(description); return this; }
            public Builder iconUrl(String iconUrl) { r.setIconUrl(iconUrl); return this; }
            public Builder bannerUrl(String bannerUrl) { r.setBannerUrl(bannerUrl); return this; }
            public Builder rules(String rules) { r.setRules(rules); return this; }
            public Builder memberCount(Integer count) { r.setMemberCount(count); return this; }
            public Builder questionCount(Integer count) { r.setQuestionCount(count); return this; }
            public Builder creator(UserSummaryDto creator) { r.setCreator(creator); return this; }
            public Builder isMember(boolean isMember) { r.setMember(isMember); return this; }
            public Builder userRole(String userRole) { r.setUserRole(userRole); return this; }
            public Builder createdAt(Instant createdAt) { r.setCreatedAt(createdAt); return this; }
            public CommunityResponse build() { return r; }
        }
    }

    public static class CommunityCreateRequest {
        @NotBlank(message = "Community name is required")
        @Size(min = 3, max = 50)
        private String name;

        @NotBlank(message = "Slug is required")
        private String slug;

        private String description;
        private String iconUrl;
        private String bannerUrl;
        private String rules;

        public CommunityCreateRequest() {}
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getIconUrl() { return iconUrl; }
        public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }
        public String getBannerUrl() { return bannerUrl; }
        public void setBannerUrl(String bannerUrl) { this.bannerUrl = bannerUrl; }
        public String getRules() { return rules; }
        public void setRules(String rules) { this.rules = rules; }
    }
}
