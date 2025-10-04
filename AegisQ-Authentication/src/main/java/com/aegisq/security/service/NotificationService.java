package com.aegisq.security.service;

import com.aegisq.security.entity.AdminNotification;
import com.aegisq.security.repository.AdminNotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final AdminNotificationRepository adminNotificationRepository;

    public void createNewUserNotification(String userId) {
        log.info("Creating new user notification for userId={}", userId);
        AdminNotification notification = AdminNotification.builder()
                .message("New user registration requires role review")
                .type(AdminNotification.NotificationType.NEW_USER_REGISTRATION)
                .targetUserId(userId)
                .read(false)
                .build();
        AdminNotification saved = adminNotificationRepository.save(notification);
        log.debug("Created AdminNotification id={} for targetUserId={}", saved.getId(), userId);
    }

    public List<AdminNotification> getPendingNotifications() {
        log.debug("Fetching pending admin notifications");
        List<AdminNotification> pending = adminNotificationRepository.findByReadFalseOrderByCreatedAtDesc();
        log.info("Found {} pending notifications", pending.size());
        return pending;
    }

    public void markNotificationAsRead(String notificationId) {
        log.info("Marking notification as read: id={}", notificationId);
        adminNotificationRepository.findById(notificationId)
                .ifPresent(notification -> {
                    notification.setRead(true);
                    adminNotificationRepository.save(notification);
                    log.debug("Notification id={} marked as read", notificationId);
                });
    }
}
