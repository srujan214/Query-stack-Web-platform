package com.querystack.question;

import com.querystack.user.UserDtos.UserSummaryDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public class QuestionDtos {

    public static class QuestionCreateRequest {
        @NotBlank(message = "Title is required")
        @Size(min = 10, max = 300, message = "Title must be between 10 and 300 characters")
        private String title;

        @NotBlank(message = "Content is required")
        @Size(min = 20, message = "Content must be at least 20 characters")
        private String content;

        @NotEmpty(message = "At least one tag is required")
        private List<String> tags;

        private Long communityId;

        public QuestionCreateRequest() {}
        public QuestionCreateRequest(String title, String content, List<String> tags, Long communityId) {
            this.title = title;
            this.content = content;
            this.tags = tags;
            this.communityId = communityId;
        }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
        public Long getCommunityId() { return communityId; }
        public void setCommunityId(Long communityId) { this.communityId = communityId; }
    }

    public static class QuestionUpdateRequest {
        @NotBlank(message = "Title is required")
        @Size(min = 10, max = 300)
        private String title;

        @NotBlank(message = "Content is required")
        private String content;

        private List<String> tags;

        public QuestionUpdateRequest() {}
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
    }

    public static class QuestionSummaryResponse {
        private Long id;
        private String title;
        private String slug;
        private String preview;
        private UserSummaryDto author;
        private String authorBadge;
        private List<String> tags;
        private Integer voteCount;
        private Integer answerCount;
        private Integer viewCount;
        private String status;
        private boolean hasAcceptedAnswer;
        private boolean isBookmarked;
        private Integer userVote; // +1, -1, 0
        private String communityName;
        private String communitySlug;
        private Instant createdAt;

        public QuestionSummaryResponse() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }
        public String getPreview() { return preview; }
        public void setPreview(String preview) { this.preview = preview; }
        public UserSummaryDto getAuthor() { return author; }
        public void setAuthor(UserSummaryDto author) { this.author = author; }
        public String getAuthorBadge() { return authorBadge; }
        public void setAuthorBadge(String authorBadge) { this.authorBadge = authorBadge; }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
        public Integer getVoteCount() { return voteCount; }
        public void setVoteCount(Integer voteCount) { this.voteCount = voteCount; }
        public Integer getAnswerCount() { return answerCount; }
        public void setAnswerCount(Integer answerCount) { this.answerCount = answerCount; }
        public Integer getViewCount() { return viewCount; }
        public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public boolean isHasAcceptedAnswer() { return hasAcceptedAnswer; }
        public void setHasAcceptedAnswer(boolean hasAcceptedAnswer) { this.hasAcceptedAnswer = hasAcceptedAnswer; }
        public boolean isBookmarked() { return isBookmarked; }
        public void setBookmarked(boolean isBookmarked) { this.isBookmarked = isBookmarked; }
        public Integer getUserVote() { return userVote; }
        public void setUserVote(Integer userVote) { this.userVote = userVote; }
        public String getCommunityName() { return communityName; }
        public void setCommunityName(String communityName) { this.communityName = communityName; }
        public String getCommunitySlug() { return communitySlug; }
        public void setCommunitySlug(String communitySlug) { this.communitySlug = communitySlug; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private QuestionSummaryResponse r = new QuestionSummaryResponse();
            public Builder id(Long id) { r.setId(id); return this; }
            public Builder title(String title) { r.setTitle(title); return this; }
            public Builder slug(String slug) { r.setSlug(slug); return this; }
            public Builder preview(String preview) { r.setPreview(preview); return this; }
            public Builder author(UserSummaryDto author) { r.setAuthor(author); return this; }
            public Builder authorBadge(String authorBadge) { r.setAuthorBadge(authorBadge); return this; }
            public Builder tags(List<String> tags) { r.setTags(tags); return this; }
            public Builder voteCount(Integer count) { r.setVoteCount(count); return this; }
            public Builder answerCount(Integer count) { r.setAnswerCount(count); return this; }
            public Builder viewCount(Integer count) { r.setViewCount(count); return this; }
            public Builder status(String status) { r.setStatus(status); return this; }
            public Builder hasAcceptedAnswer(boolean has) { r.setHasAcceptedAnswer(has); return this; }
            public Builder isBookmarked(boolean bookmarked) { r.setBookmarked(bookmarked); return this; }
            public Builder userVote(Integer vote) { r.setUserVote(vote); return this; }
            public Builder communityName(String name) { r.setCommunityName(name); return this; }
            public Builder communitySlug(String slug) { r.setCommunitySlug(slug); return this; }
            public Builder createdAt(Instant createdAt) { r.setCreatedAt(createdAt); return this; }
            public QuestionSummaryResponse build() { return r; }
        }
    }

    public static class QuestionDetailResponse {
        private Long id;
        private String title;
        private String slug;
        private String content;
        private UserSummaryDto author;
        private String authorBadge;
        private List<String> tags;
        private Integer voteCount;
        private Integer answerCount;
        private Integer viewCount;
        private Long acceptedAnswerId;
        private String status;
        private boolean isBookmarked;
        private Integer userVote;
        private String communityName;
        private String communitySlug;
        private String aiSummary;
        private Instant createdAt;
        private Instant updatedAt;

        public QuestionDetailResponse() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public UserSummaryDto getAuthor() { return author; }
        public void setAuthor(UserSummaryDto author) { this.author = author; }
        public String getAuthorBadge() { return authorBadge; }
        public void setAuthorBadge(String authorBadge) { this.authorBadge = authorBadge; }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
        public Integer getVoteCount() { return voteCount; }
        public void setVoteCount(Integer voteCount) { this.voteCount = voteCount; }
        public Integer getAnswerCount() { return answerCount; }
        public void setAnswerCount(Integer answerCount) { this.answerCount = answerCount; }
        public Integer getViewCount() { return viewCount; }
        public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
        public Long getAcceptedAnswerId() { return acceptedAnswerId; }
        public void setAcceptedAnswerId(Long acceptedAnswerId) { this.acceptedAnswerId = acceptedAnswerId; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public boolean isBookmarked() { return isBookmarked; }
        public void setBookmarked(boolean isBookmarked) { this.isBookmarked = isBookmarked; }
        public Integer getUserVote() { return userVote; }
        public void setUserVote(Integer userVote) { this.userVote = userVote; }
        public String getCommunityName() { return communityName; }
        public void setCommunityName(String communityName) { this.communityName = communityName; }
        public String getCommunitySlug() { return communitySlug; }
        public void setCommunitySlug(String communitySlug) { this.communitySlug = communitySlug; }
        public String getAiSummary() { return aiSummary; }
        public void setAiSummary(String aiSummary) { this.aiSummary = aiSummary; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
        public Instant getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private QuestionDetailResponse r = new QuestionDetailResponse();
            public Builder id(Long id) { r.setId(id); return this; }
            public Builder title(String title) { r.setTitle(title); return this; }
            public Builder slug(String slug) { r.setSlug(slug); return this; }
            public Builder content(String content) { r.setContent(content); return this; }
            public Builder author(UserSummaryDto author) { r.setAuthor(author); return this; }
            public Builder authorBadge(String authorBadge) { r.setAuthorBadge(authorBadge); return this; }
            public Builder tags(List<String> tags) { r.setTags(tags); return this; }
            public Builder voteCount(Integer count) { r.setVoteCount(count); return this; }
            public Builder answerCount(Integer count) { r.setAnswerCount(count); return this; }
            public Builder viewCount(Integer count) { r.setViewCount(count); return this; }
            public Builder acceptedAnswerId(Long id) { r.setAcceptedAnswerId(id); return this; }
            public Builder status(String status) { r.setStatus(status); return this; }
            public Builder isBookmarked(boolean bookmarked) { r.setBookmarked(bookmarked); return this; }
            public Builder userVote(Integer vote) { r.setUserVote(vote); return this; }
            public Builder communityName(String name) { r.setCommunityName(name); return this; }
            public Builder communitySlug(String slug) { r.setCommunitySlug(slug); return this; }
            public Builder aiSummary(String summary) { r.setAiSummary(summary); return this; }
            public Builder createdAt(Instant createdAt) { r.setCreatedAt(createdAt); return this; }
            public Builder updatedAt(Instant updatedAt) { r.setUpdatedAt(updatedAt); return this; }
            public QuestionDetailResponse build() { return r; }
        }
    }

    public static class QuestionDraftDto {
        private String title;
        private String content;
        private String tags;
        private Long communityId;
        private Instant updatedAt;

        public QuestionDraftDto() {}
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getTags() { return tags; }
        public void setTags(String tags) { this.tags = tags; }
        public Long getCommunityId() { return communityId; }
        public void setCommunityId(Long communityId) { this.communityId = communityId; }
        public Instant getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private QuestionDraftDto d = new QuestionDraftDto();
            public Builder title(String title) { d.setTitle(title); return this; }
            public Builder content(String content) { d.setContent(content); return this; }
            public Builder tags(String tags) { d.setTags(tags); return this; }
            public Builder communityId(Long id) { d.setCommunityId(id); return this; }
            public Builder updatedAt(Instant updatedAt) { d.setUpdatedAt(updatedAt); return this; }
            public QuestionDraftDto build() { return d; }
        }
    }
}
