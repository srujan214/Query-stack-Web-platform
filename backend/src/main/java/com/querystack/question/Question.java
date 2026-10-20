package com.querystack.question;

import com.querystack.community.Community;
import com.querystack.tag.Tag;
import com.querystack.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(nullable = false, unique = true, length = 350)
    private String slug;

    @Column(columnDefinition = "LONGTEXT", nullable = false)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_id")
    private Community community;

    @Column(nullable = false, length = 30)
    private String status = "OPEN";

    @Column(name = "vote_count", nullable = false)
    private Integer voteCount = 0;

    @Column(name = "answer_count", nullable = false)
    private Integer answerCount = 0;

    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    @Column(name = "accepted_answer_id")
    private Long acceptedAnswerId;

    @Column(name = "is_pinned", nullable = false)
    private Boolean isPinned = false;

    @Column(name = "is_draft", nullable = false)
    private Boolean isDraft = false;

    @Column(name = "ai_summary", columnDefinition = "TEXT")
    private String aiSummary;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "question_tags",
            joinColumns = @JoinColumn(name = "question_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Question() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }
    public Community getCommunity() { return community; }
    public void setCommunity(Community community) { this.community = community; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getVoteCount() { return voteCount; }
    public void setVoteCount(Integer voteCount) { this.voteCount = voteCount; }
    public Integer getAnswerCount() { return answerCount; }
    public void setAnswerCount(Integer answerCount) { this.answerCount = answerCount; }
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    public Long getAcceptedAnswerId() { return acceptedAnswerId; }
    public void setAcceptedAnswerId(Long acceptedAnswerId) { this.acceptedAnswerId = acceptedAnswerId; }
    public Boolean getIsPinned() { return isPinned; }
    public void setIsPinned(Boolean isPinned) { this.isPinned = isPinned; }
    public Boolean getIsDraft() { return isDraft; }
    public void setIsDraft(Boolean isDraft) { this.isDraft = isDraft; }
    public String getAiSummary() { return aiSummary; }
    public void setAiSummary(String aiSummary) { this.aiSummary = aiSummary; }
    public Set<Tag> getTags() { return tags; }
    public void setTags(Set<Tag> tags) { this.tags = tags; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Question q = new Question();
        public Builder id(Long id) { q.setId(id); return this; }
        public Builder title(String title) { q.setTitle(title); return this; }
        public Builder slug(String slug) { q.setSlug(slug); return this; }
        public Builder content(String content) { q.setContent(content); return this; }
        public Builder author(User author) { q.setAuthor(author); return this; }
        public Builder community(Community community) { q.setCommunity(community); return this; }
        public Builder status(String status) { q.setStatus(status); return this; }
        public Builder voteCount(Integer count) { q.setVoteCount(count); return this; }
        public Builder answerCount(Integer count) { q.setAnswerCount(count); return this; }
        public Builder viewCount(Integer count) { q.setViewCount(count); return this; }
        public Builder acceptedAnswerId(Long id) { q.setAcceptedAnswerId(id); return this; }
        public Builder isPinned(Boolean pinned) { q.setIsPinned(pinned); return this; }
        public Builder isDraft(Boolean draft) { q.setIsDraft(draft); return this; }
        public Builder aiSummary(String summary) { q.setAiSummary(summary); return this; }
        public Builder tags(Set<Tag> tags) { q.setTags(tags); return this; }
        public Builder createdAt(Instant createdAt) { q.setCreatedAt(createdAt); return this; }
        public Question build() { return q; }
    }
}
