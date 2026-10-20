package com.querystack.comment;

import com.querystack.user.UserDtos.UserSummaryDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class CommentDtos {

    public static class CommentCreateRequest {
        @NotBlank(message = "Comment cannot be empty")
        @Size(min = 3, max = 1000, message = "Comment must be between 3 and 1000 characters")
        private String content;

        private Long questionId;
        private Long answerId;

        public CommentCreateRequest() {}
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }
        public Long getAnswerId() { return answerId; }
        public void setAnswerId(Long answerId) { this.answerId = answerId; }
    }

    public static class CommentResponse {
        private Long id;
        private String content;
        private UserSummaryDto author;
        private Long questionId;
        private Long answerId;
        private Instant createdAt;

        public CommentResponse() {}
        public CommentResponse(Long id, String content, UserSummaryDto author, Long questionId, Long answerId, Instant createdAt) {
            this.id = id;
            this.content = content;
            this.author = author;
            this.questionId = questionId;
            this.answerId = answerId;
            this.createdAt = createdAt;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public UserSummaryDto getAuthor() { return author; }
        public void setAuthor(UserSummaryDto author) { this.author = author; }
        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }
        public Long getAnswerId() { return answerId; }
        public void setAnswerId(Long answerId) { this.answerId = answerId; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private Long id;
            private String content;
            private UserSummaryDto author;
            private Long questionId;
            private Long answerId;
            private Instant createdAt;

            public Builder id(Long id) { this.id = id; return this; }
            public Builder content(String content) { this.content = content; return this; }
            public Builder author(UserSummaryDto author) { this.author = author; return this; }
            public Builder questionId(Long questionId) { this.questionId = questionId; return this; }
            public Builder answerId(Long answerId) { this.answerId = answerId; return this; }
            public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
            public CommentResponse build() {
                return new CommentResponse(id, content, author, questionId, answerId, createdAt);
            }
        }
    }
}
