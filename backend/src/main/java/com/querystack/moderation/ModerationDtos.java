package com.querystack.moderation;

import com.querystack.user.UserDtos.UserSummaryDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public class ModerationDtos {

    public static class ReportCreateRequest {
        @NotBlank(message = "Target type is required")
        private String targetType;

        @NotNull(message = "Target ID is required")
        private Long targetId;

        @NotBlank(message = "Reason is required")
        private String reason;

        private String details;

        public ReportCreateRequest() {}
        public String getTargetType() { return targetType; }
        public void setTargetType(String targetType) { this.targetType = targetType; }
        public Long getTargetId() { return targetId; }
        public void setTargetId(Long targetId) { this.targetId = targetId; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public String getDetails() { return details; }
        public void setDetails(String details) { this.details = details; }
    }

    public static class ReportResponse {
        private Long id;
        private UserSummaryDto reporter;
        private String targetType;
        private Long targetId;
        private String reason;
        private String details;
        private String status;
        private UserSummaryDto moderator;
        private String moderatorNotes;
        private Instant createdAt;
        private Instant updatedAt;

        public ReportResponse() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public UserSummaryDto getReporter() { return reporter; }
        public void setReporter(UserSummaryDto reporter) { this.reporter = reporter; }
        public String getTargetType() { return targetType; }
        public void setTargetType(String targetType) { this.targetType = targetType; }
        public Long getTargetId() { return targetId; }
        public void setTargetId(Long targetId) { this.targetId = targetId; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public String getDetails() { return details; }
        public void setDetails(String details) { this.details = details; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public UserSummaryDto getModerator() { return moderator; }
        public void setModerator(UserSummaryDto moderator) { this.moderator = moderator; }
        public String getModeratorNotes() { return moderatorNotes; }
        public void setModeratorNotes(String moderatorNotes) { this.moderatorNotes = moderatorNotes; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
        public Instant getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private ReportResponse r = new ReportResponse();
            public Builder id(Long id) { r.setId(id); return this; }
            public Builder reporter(UserSummaryDto reporter) { r.setReporter(reporter); return this; }
            public Builder targetType(String targetType) { r.setTargetType(targetType); return this; }
            public Builder targetId(Long targetId) { r.setTargetId(targetId); return this; }
            public Builder reason(String reason) { r.setReason(reason); return this; }
            public Builder details(String details) { r.setDetails(details); return this; }
            public Builder status(String status) { r.setStatus(status); return this; }
            public Builder moderator(UserSummaryDto moderator) { r.setModerator(moderator); return this; }
            public Builder moderatorNotes(String moderatorNotes) { r.setModeratorNotes(moderatorNotes); return this; }
            public Builder createdAt(Instant createdAt) { r.setCreatedAt(createdAt); return this; }
            public Builder updatedAt(Instant updatedAt) { r.setUpdatedAt(updatedAt); return this; }
            public ReportResponse build() { return r; }
        }
    }

    public static class ModerationActionRequest {
        @NotNull(message = "Report ID is required")
        private Long reportId;

        @NotBlank(message = "Action type is required")
        private String actionType;

        private String notes;

        public ModerationActionRequest() {}
        public Long getReportId() { return reportId; }
        public void setReportId(Long reportId) { this.reportId = reportId; }
        public String getActionType() { return actionType; }
        public void setActionType(String actionType) { this.actionType = actionType; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class ModerationActionResponse {
        private Long id;
        private UserSummaryDto moderator;
        private String actionType;
        private String targetType;
        private Long targetId;
        private String reason;
        private Instant createdAt;

        public ModerationActionResponse() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public UserSummaryDto getModerator() { return moderator; }
        public void setModerator(UserSummaryDto moderator) { this.moderator = moderator; }
        public String getActionType() { return actionType; }
        public void setActionType(String actionType) { this.actionType = actionType; }
        public String getTargetType() { return targetType; }
        public void setTargetType(String targetType) { this.targetType = targetType; }
        public Long getTargetId() { return targetId; }
        public void setTargetId(Long targetId) { this.targetId = targetId; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private ModerationActionResponse a = new ModerationActionResponse();
            public Builder id(Long id) { a.setId(id); return this; }
            public Builder moderator(UserSummaryDto moderator) { a.setModerator(moderator); return this; }
            public Builder actionType(String actionType) { a.setActionType(actionType); return this; }
            public Builder targetType(String targetType) { a.setTargetType(targetType); return this; }
            public Builder targetId(Long targetId) { a.setTargetId(targetId); return this; }
            public Builder reason(String reason) { a.setReason(reason); return this; }
            public Builder createdAt(Instant createdAt) { a.setCreatedAt(createdAt); return this; }
            public ModerationActionResponse build() { return a; }
        }
    }
}
