package com.querystack.question;

import com.querystack.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "question_drafts")
public class QuestionDraft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 300)
    private String title;

    @Column(columnDefinition = "LONGTEXT")
    private String content;

    @Column(length = 255)
    private String tags;

    @Column(name = "community_id")
    private Long communityId;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public QuestionDraft() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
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
        private QuestionDraft d = new QuestionDraft();
        public Builder id(Long id) { d.setId(id); return this; }
        public Builder user(User user) { d.setUser(user); return this; }
        public Builder title(String title) { d.setTitle(title); return this; }
        public Builder content(String content) { d.setContent(content); return this; }
        public Builder tags(String tags) { d.setTags(tags); return this; }
        public Builder communityId(Long communityId) { d.setCommunityId(communityId); return this; }
        public QuestionDraft build() { return d; }
    }
}
