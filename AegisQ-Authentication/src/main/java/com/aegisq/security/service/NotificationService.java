package com.aegisq.security.service;

import com.aegisq.security.entity.AdminNotification;
import com.aegisq.security.repository.AdminNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final AdminNotificationRepository adminNotificationRepository;

    public void createNewUserNotification(String userId) {
        AdminNotification notification = AdminNotification.builder()
                .message("New user registration requires role review")
                .type(AdminNotification.NotificationType.NEW_USER_REGISTRATION)
                .targetUserId(userId)
                .read(false)
                .build();
        adminNotificationRepository.save(notification);
    }

    public List<AdminNotification> getPendingNotifications() {
        return adminNotificationRepository.findByReadFalseOrderByCreatedAtDesc();
    }

    public void markNotificationAsRead(String notificationId) {
        adminNotificationRepository.findById(notificationId)
                .ifPresent(notification -> {
                    notification.setRead(true);
                    adminNotificationRepository.save(notification);
                });
    }
}
