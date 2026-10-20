package com.querystack.vote;

import com.querystack.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "votes", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "target_type", "target_id"})
})
public class Vote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "target_type", nullable = false, length = 20)
    private String targetType; // QUESTION or ANSWER

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    @Column(name = "vote_type", nullable = false)
    private Short voteType; // 1 (upvote) or -1 (downvote)

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Vote() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
    public Short getVoteType() { return voteType; }
    public void setVoteType(Short voteType) { this.voteType = voteType; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Vote v = new Vote();
        public Builder id(Long id) { v.setId(id); return this; }
        public Builder user(User user) { v.setUser(user); return this; }
        public Builder targetType(String targetType) { v.setTargetType(targetType); return this; }
        public Builder targetId(Long targetId) { v.setTargetId(targetId); return this; }
        public Builder voteType(Short voteType) { v.setVoteType(voteType); return this; }
        public Vote build() { return v; }
    }
}
