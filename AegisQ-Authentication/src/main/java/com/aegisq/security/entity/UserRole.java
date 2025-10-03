package com.aegisq.security.entity;

public enum UserRole {
    SUPER_ADMIN,
    ADMIN,
    USER,
    SOFTWARE_ENGINEER,
    PUBLISHER,
    SENIOR_PUBLISHER;

    public boolean isAdminRole() {
        return this == SUPER_ADMIN || this == ADMIN;
    }

    public boolean canManageRole(UserRole targetRole) {
        if (this == SUPER_ADMIN) {
            return true;
        }
        if (this == ADMIN) {
            return targetRole != SUPER_ADMIN;
        }
        return false;
    }
}
