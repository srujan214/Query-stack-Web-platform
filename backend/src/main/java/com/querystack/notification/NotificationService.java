package com.querystack.notification;

import com.querystack.common.Exceptions.ResourceNotFoundException;
import com.querystack.notification.NotificationDtos.NotificationResponse;
import com.querystack.user.User;
import com.querystack.user.UserDtos.UserSummaryDto;
import com.querystack.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository,
                               SimpMessagingTemplate messagingTemplate) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Async
    @Transactional
    public void sendNotification(Long recipientId, Long actorId, String type, String title, String message, String link) {
        if (recipientId.equals(actorId)) {
            return;
        }

        User recipient = userRepository.findById(recipientId).orElse(null);
        if (recipient == null) return;

        User actor = actorId != null ? userRepository.findById(actorId).orElse(null) : null;

        Notification notification = Notification.builder()
                .recipient(recipient)
                .actor(actor)
                .type(type)
                .title(title)
                .message(message)
                .link(link)
                .isRead(false)
                .build();

        Notification saved = notificationRepository.save(notification);

        try {
            NotificationResponse dto = mapToDto(saved);
            messagingTemplate.convertAndSend("/topic/notifications/" + recipientId, dto);
        } catch (Exception e) {
            log.warn("Failed to send WebSocket notification to user {}: {}", recipientId, e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByRecipientIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (notification.getRecipient().getId().equals(userId)) {
            notification.setIsRead(true);
            notificationRepository.save(notification);
        }
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    public NotificationResponse mapToDto(Notification notif) {
        UserSummaryDto actorDto = null;
        if (notif.getActor() != null) {
            actorDto = UserSummaryDto.builder()
                    .id(notif.getActor().getId())
                    .username(notif.getActor().getUsername())
                    .fullName(notif.getActor().getFullName())
                    .avatarUrl(notif.getActor().getAvatarUrl())
                    .reputation(notif.getActor().getReputation())
                    .level(notif.getActor().getLevel())
                    .role(notif.getActor().getRole())
                    .build();
        }

        return NotificationResponse.builder()
                .id(notif.getId())
                .type(notif.getType())
                .title(notif.getTitle())
                .message(notif.getMessage())
                .link(notif.getLink())
                .isRead(Boolean.TRUE.equals(notif.getIsRead()))
                .actor(actorDto)
                .createdAt(notif.getCreatedAt())
                .build();
    }
}
