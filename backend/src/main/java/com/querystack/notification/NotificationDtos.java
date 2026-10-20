package com.querystack.notification;

import com.querystack.user.UserDtos.UserSummaryDto;

import java.time.Instant;

public class NotificationDtos {

    public static class NotificationResponse {
        private Long id;
        private String type;
        private String title;
        private String message;
        private String link;
        private boolean isRead;
        private UserSummaryDto actor;
        private Instant createdAt;

        public NotificationResponse() {}
        public NotificationResponse(Long id, String type, String title, String message, String link, boolean isRead, UserSummaryDto actor, Instant createdAt) {
            this.id = id;
            this.type = type;
            this.title = title;
            this.message = message;
            this.link = link;
            this.isRead = isRead;
            this.actor = actor;
            this.createdAt = createdAt;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getLink() { return link; }
        public void setLink(String link) { this.link = link; }
        public boolean isRead() { return isRead; }
        public void setRead(boolean isRead) { this.isRead = isRead; }
        public UserSummaryDto getActor() { return actor; }
        public void setActor(UserSummaryDto actor) { this.actor = actor; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private NotificationResponse r = new NotificationResponse();
            public Builder id(Long id) { r.setId(id); return this; }
            public Builder type(String type) { r.setType(type); return this; }
            public Builder title(String title) { r.setTitle(title); return this; }
            public Builder message(String message) { r.setMessage(message); return this; }
            public Builder link(String link) { r.setLink(link); return this; }
            public Builder isRead(boolean isRead) { r.setRead(isRead); return this; }
            public Builder actor(UserSummaryDto actor) { r.setActor(actor); return this; }
            public Builder createdAt(Instant createdAt) { r.setCreatedAt(createdAt); return this; }
            public NotificationResponse build() { return r; }
        }
    }

    public static class UnreadCountResponse {
        private long unreadCount;

        public UnreadCountResponse() {}
        public UnreadCountResponse(long unreadCount) { this.unreadCount = unreadCount; }
        public long getUnreadCount() { return unreadCount; }
        public void setUnreadCount(long unreadCount) { this.unreadCount = unreadCount; }
    }
}
