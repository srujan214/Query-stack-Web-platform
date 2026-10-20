package com.querystack.vote;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class VoteDtos {

    public static class VoteRequest {
        @NotBlank(message = "targetType must be QUESTION or ANSWER")
        private String targetType;

        @NotNull(message = "targetId is required")
        private Long targetId;

        @NotNull(message = "voteType must be 1 or -1")
        @Min(-1)
        @Max(1)
        private Short voteType;

        public VoteRequest() {}
        public VoteRequest(String targetType, Long targetId, Short voteType) {
            this.targetType = targetType;
            this.targetId = targetId;
            this.voteType = voteType;
        }
        public String getTargetType() { return targetType; }
        public void setTargetType(String targetType) { this.targetType = targetType; }
        public Long getTargetId() { return targetId; }
        public void setTargetId(Long targetId) { this.targetId = targetId; }
        public Short getVoteType() { return voteType; }
        public void setVoteType(Short voteType) { this.voteType = voteType; }
    }

    public static class VoteResponse {
        private String targetType;
        private Long targetId;
        private int totalVotes;
        private int userVote;

        public VoteResponse() {}
        public VoteResponse(String targetType, Long targetId, int totalVotes, int userVote) {
            this.targetType = targetType;
            this.targetId = targetId;
            this.totalVotes = totalVotes;
            this.userVote = userVote;
        }

        public String getTargetType() { return targetType; }
        public void setTargetType(String targetType) { this.targetType = targetType; }
        public Long getTargetId() { return targetId; }
        public void setTargetId(Long targetId) { this.targetId = targetId; }
        public int getTotalVotes() { return totalVotes; }
        public void setTotalVotes(int totalVotes) { this.totalVotes = totalVotes; }
        public int getUserVote() { return userVote; }
        public void setUserVote(int userVote) { this.userVote = userVote; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String targetType;
            private Long targetId;
            private int totalVotes;
            private int userVote;

            public Builder targetType(String targetType) { this.targetType = targetType; return this; }
            public Builder targetId(Long targetId) { this.targetId = targetId; return this; }
            public Builder totalVotes(int totalVotes) { this.totalVotes = totalVotes; return this; }
            public Builder userVote(int userVote) { this.userVote = userVote; return this; }
            public VoteResponse build() {
                return new VoteResponse(targetType, targetId, totalVotes, userVote);
            }
        }
    }
}
