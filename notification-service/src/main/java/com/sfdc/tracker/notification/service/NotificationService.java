package com.sfdc.tracker.notification.service;

import com.sfdc.tracker.notification.dto.NotificationRequest;
import com.sfdc.tracker.notification.dto.NotificationResponse;
import com.sfdc.tracker.notification.entity.Notification;
import com.sfdc.tracker.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public NotificationResponse createNotification(NotificationRequest request) {
        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .title(request.getTitle())
                .message(request.getMessage())
                .status("UNREAD")
                .referenceId(request.getReferenceId())
                .build();

        notification = notificationRepository.save(notification);
        return toResponse(notification);
    }

    public Page<NotificationResponse> getUserNotifications(String userId, String status, int page, int size) {
        Page<Notification> notifications;
        if (status != null && !status.isBlank()) {
            notifications = notificationRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                    userId, status, PageRequest.of(page, size));
        } else {
            notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(
                    userId, PageRequest.of(page, size));
        }
        return notifications.map(this::toResponse);
    }

    @Transactional
    public NotificationResponse markAsRead(UUID id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));

        notification.setStatus("READ");
        notification = notificationRepository.save(notification);
        return toResponse(notification);
    }

    public Map<String, Object> getUnreadCount(String userId) {
        long count = notificationRepository.countByUserIdAndStatus(userId, "UNREAD");
        Map<String, Object> result = new HashMap<>();
        result.put("unreadCount", count);
        return result;
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .userId(n.getUserId())
                .type(n.getType())
                .title(n.getTitle())
                .message(n.getMessage())
                .status(n.getStatus())
                .referenceId(n.getReferenceId())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
