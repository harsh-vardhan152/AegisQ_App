package com.aegisq.security.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class RoleManagementException extends RuntimeException {
    private final HttpStatus status;
    private final String errorCode;

    public RoleManagementException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public static RoleManagementException insufficientPrivileges() {
        return new RoleManagementException(
            "You do not have sufficient privileges to perform this action",
            HttpStatus.FORBIDDEN,
            "INSUFFICIENT_PRIVILEGES"
        );
    }

    public static RoleManagementException cannotModifySuperAdmin() {
        return new RoleManagementException(
            "Regular admins cannot modify SUPER_ADMIN roles",
            HttpStatus.FORBIDDEN,
            "CANNOT_MODIFY_SUPER_ADMIN"
        );
    }

    public static RoleManagementException lastSuperAdmin() {
        return new RoleManagementException(
            "Cannot remove the last SUPER_ADMIN from the system",
            HttpStatus.FORBIDDEN,
            "LAST_SUPER_ADMIN"
        );
    }

    public static RoleManagementException invalidRole() {
        return new RoleManagementException(
            "Invalid role specified",
            HttpStatus.BAD_REQUEST,
            "INVALID_ROLE"
        );
    }
}
