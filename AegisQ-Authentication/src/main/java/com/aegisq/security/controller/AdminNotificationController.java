package com.aegisq.security.controller;

import com.aegisq.security.entity.AdminNotification;
import com.aegisq.security.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/notifications")
@RequiredArgsConstructor
public class AdminNotificationController {

    private final NotificationService notificationService;

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public List<AdminNotification> getPendingNotifications() {
        return notificationService.getPendingNotifications();
    }

    @PutMapping("/{notificationId}/mark-read")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public void markNotificationAsRead(@PathVariable String notificationId) {
        notificationService.markNotificationAsRead(notificationId);
    }
}
