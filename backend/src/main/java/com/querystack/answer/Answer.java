package com.querystack.answer;

import com.querystack.question.Question;
import com.querystack.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "answers")
public class Answer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(columnDefinition = "LONGTEXT", nullable = false)
    private String content;

    @Column(name = "vote_count", nullable = false)
    private Integer voteCount = 0;

    @Column(name = "is_accepted", nullable = false)
    private Boolean isAccepted = false;

    @Column(name = "is_ai_generated", nullable = false)
    private Boolean isAiGenerated = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Answer() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }
    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getVoteCount() { return voteCount; }
    public void setVoteCount(Integer voteCount) { this.voteCount = voteCount; }
    public Boolean getIsAccepted() { return isAccepted; }
    public void setIsAccepted(Boolean isAccepted) { this.isAccepted = isAccepted; }
    public Boolean getIsAiGenerated() { return isAiGenerated; }
    public void setIsAiGenerated(Boolean isAiGenerated) { this.isAiGenerated = isAiGenerated; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Answer a = new Answer();
        public Builder id(Long id) { a.setId(id); return this; }
        public Builder question(Question question) { a.setQuestion(question); return this; }
        public Builder author(User author) { a.setAuthor(author); return this; }
        public Builder content(String content) { a.setContent(content); return this; }
        public Builder voteCount(Integer count) { a.setVoteCount(count); return this; }
        public Builder isAccepted(Boolean accepted) { a.setIsAccepted(accepted); return this; }
        public Builder isAiGenerated(Boolean ai) { a.setIsAiGenerated(ai); return this; }
        public Builder createdAt(Instant createdAt) { a.setCreatedAt(createdAt); return this; }
        public Answer build() { return a; }
    }
}
