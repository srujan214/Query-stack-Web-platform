package com.querystack.answer;

import com.querystack.user.UserDtos.UserSummaryDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class AnswerDtos {

    public static class AnswerCreateRequest {
        @NotBlank(message = "Answer content cannot be empty")
        @Size(min = 10, message = "Answer must be at least 10 characters long")
        private String content;

        private Boolean isAiGenerated;

        public AnswerCreateRequest() {}
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Boolean getIsAiGenerated() { return isAiGenerated; }
        public void setIsAiGenerated(Boolean isAiGenerated) { this.isAiGenerated = isAiGenerated; }
    }

    public static class AnswerUpdateRequest {
        @NotBlank(message = "Answer content cannot be empty")
        @Size(min = 10, message = "Answer must be at least 10 characters long")
        private String content;

        public AnswerUpdateRequest() {}
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }

    public static class AnswerResponse {
        private Long id;
        private Long questionId;
        private String content;
        private UserSummaryDto author;
        private String authorBadge;
        private Integer voteCount;
        private boolean isAccepted;
        private boolean isAiGenerated;
        private Integer userVote; // +1, -1, 0
        private Instant createdAt;
        private Instant updatedAt;

        public AnswerResponse() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public UserSummaryDto getAuthor() { return author; }
        public void setAuthor(UserSummaryDto author) { this.author = author; }
        public String getAuthorBadge() { return authorBadge; }
        public void setAuthorBadge(String authorBadge) { this.authorBadge = authorBadge; }
        public Integer getVoteCount() { return voteCount; }
        public void setVoteCount(Integer voteCount) { this.voteCount = voteCount; }
        public boolean isAccepted() { return isAccepted; }
        public void setAccepted(boolean isAccepted) { this.isAccepted = isAccepted; }
        public boolean isAiGenerated() { return isAiGenerated; }
        public void setAiGenerated(boolean isAiGenerated) { this.isAiGenerated = isAiGenerated; }
        public Integer getUserVote() { return userVote; }
        public void setUserVote(Integer userVote) { this.userVote = userVote; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
        public Instant getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private AnswerResponse r = new AnswerResponse();
            public Builder id(Long id) { r.setId(id); return this; }
            public Builder questionId(Long qId) { r.setQuestionId(qId); return this; }
            public Builder content(String content) { r.setContent(content); return this; }
            public Builder author(UserSummaryDto author) { r.setAuthor(author); return this; }
            public Builder authorBadge(String authorBadge) { r.setAuthorBadge(authorBadge); return this; }
            public Builder voteCount(Integer count) { r.setVoteCount(count); return this; }
            public Builder isAccepted(boolean accepted) { r.setAccepted(accepted); return this; }
            public Builder isAiGenerated(boolean ai) { r.setAiGenerated(ai); return this; }
            public Builder userVote(Integer vote) { r.setUserVote(vote); return this; }
            public Builder createdAt(Instant createdAt) { r.setCreatedAt(createdAt); return this; }
            public Builder updatedAt(Instant updatedAt) { r.setUpdatedAt(updatedAt); return this; }
            public AnswerResponse build() { return r; }
        }
    }
}
