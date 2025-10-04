package com.aegisq.security.service;

import com.aegisq.security.entity.AdminNotification;
import com.aegisq.security.entity.User;
import com.aegisq.security.entity.UserRole;
import com.aegisq.security.exception.RoleManagementException;
import com.aegisq.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoleManagementService {

    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public User updateUserRoles(String targetUserId, Set<UserRole> newRoles) {
        log.info("Request to update roles for targetUserId={} to {}", targetUserId, newRoles);
        // Get current user
        User currentUser = getCurrentUser();
        log.debug("Current user resolved: id={} email={}", currentUser.getId(), currentUser.getEmail());

        // Get target user
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RoleManagementException(
                    "User not found",
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "USER_NOT_FOUND"
                ));

        log.debug("Target user found: id={} email={} roles={}", targetUser.getId(), targetUser.getEmail(), targetUser.getRoles());

        // Check if current user is trying to modify their own roles
        if (currentUser.getId().equals(targetUserId)) {
            log.warn("User {} attempted to modify their own roles", currentUser.getEmail());
            throw new RoleManagementException(
                "Users cannot modify their own roles",
                org.springframework.http.HttpStatus.FORBIDDEN,
                "SELF_MODIFICATION_NOT_ALLOWED"
            );
        }

        // Validate role modifications based on current user's role
        validateRoleModification(currentUser, targetUser, newRoles);

        // Update roles
        targetUser.setRoles(newRoles);
        targetUser.setUpdatedBy(currentUser);

        // Mark any pending notifications for this user as read
        notificationService.getPendingNotifications().stream()
            .filter(notification ->
                notification.getTargetUserId().equals(targetUserId) &&
                notification.getType() == AdminNotification.NotificationType.NEW_USER_REGISTRATION)
            .forEach(notification -> {
                notificationService.markNotificationAsRead(notification.getId());
                log.debug("Marked notification id={} as read for user {}", notification.getId(), targetUserId);
            });

        User saved = userRepository.save(targetUser);
        log.info("Updated roles for user id={} newRoles={}", saved.getId(), saved.getRoles());
        return saved;
    }

    private void validateRoleModification(User currentUser, User targetUser, Set<UserRole> newRoles) {
        log.debug("Validating role modification by user {} on target {}", currentUser.getEmail(), targetUser.getEmail());
        // Only SUPER_ADMIN and ADMIN can modify roles
        if (!currentUser.getRoles().stream().anyMatch(UserRole::isAdminRole)) {
            log.warn("Insufficient privileges: user {} roles={}", currentUser.getEmail(), currentUser.getRoles());
            throw RoleManagementException.insufficientPrivileges();
        }

        // If current user is ADMIN (not SUPER_ADMIN)
        if (!currentUser.getRoles().contains(UserRole.SUPER_ADMIN)) {
            // Check if trying to assign or modify SUPER_ADMIN
            if (newRoles.contains(UserRole.SUPER_ADMIN) ||
                targetUser.getRoles().contains(UserRole.SUPER_ADMIN)) {
                log.warn("Admin {} attempted to assign/modify SUPER_ADMIN", currentUser.getEmail());
                throw RoleManagementException.cannotModifySuperAdmin();
            }
        }

        // Prevent removing last SUPER_ADMIN
        if (targetUser.getRoles().contains(UserRole.SUPER_ADMIN) &&
            !newRoles.contains(UserRole.SUPER_ADMIN)) {
            long superAdminCount = userRepository.countByRolesContaining(UserRole.SUPER_ADMIN);
            log.debug("Current SUPER_ADMIN count={}", superAdminCount);
            if (superAdminCount <= 1) {
                log.warn("Attempt to remove last SUPER_ADMIN by {}", currentUser.getEmail());
                throw RoleManagementException.lastSuperAdmin();
            }
        }
    }

    @Transactional
    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RoleManagementException(
                    "Current user not found",
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "CURRENT_USER_NOT_FOUND"
                ));
    }

    @Transactional
    public Set<UserRole> getAvailableRolesForCurrentUser() {
        User currentUser = getCurrentUser();
        Set<UserRole> availableRoles = new HashSet<>();

        if (currentUser.getRoles().contains(UserRole.SUPER_ADMIN)) {
            // SUPER_ADMIN can assign any role
            availableRoles.addAll(Set.of(UserRole.values()));
        } else if (currentUser.getRoles().contains(UserRole.ADMIN)) {
            // ADMIN can assign any role except SUPER_ADMIN
            availableRoles.addAll(Set.of(
                UserRole.ADMIN,
                UserRole.USER,
                UserRole.SOFTWARE_ENGINEER,
                UserRole.PUBLISHER,
                UserRole.SENIOR_PUBLISHER
            ));
        }

        log.debug("Available roles for user {}: {}", currentUser.getEmail(), availableRoles);
        return availableRoles;
    }
}
