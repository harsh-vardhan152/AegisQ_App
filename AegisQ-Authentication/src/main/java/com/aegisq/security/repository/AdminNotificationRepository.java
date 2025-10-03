package com.aegisq.security.repository;

import com.aegisq.security.entity.AdminNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdminNotificationRepository extends JpaRepository<AdminNotification, String> {
    List<AdminNotification> findByReadFalseOrderByCreatedAtDesc();
    List<AdminNotification> findAllByOrderByCreatedAtDesc();
}
