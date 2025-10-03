package com.aegisq.security.controller;

import com.aegisq.security.dto.ApiResponse;
import com.aegisq.security.dto.UpdateRolesRequest;
import com.aegisq.security.entity.User;
import com.aegisq.security.entity.UserRole;
import com.aegisq.security.service.RoleManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/admin/roles")
@RequiredArgsConstructor
public class RoleManagementController {

    private final RoleManagementService roleManagementService;

    @PutMapping("/users/{userId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<User>> updateUserRoles(
            @PathVariable String userId,
            @Valid @RequestBody UpdateRolesRequest request) {
        User updatedUser = roleManagementService.updateUserRoles(userId, request.getRoles());
        return ResponseEntity.ok(ApiResponse.success(updatedUser));
    }

    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Set<UserRole>>> getAvailableRoles() {
        Set<UserRole> availableRoles = roleManagementService.getAvailableRolesForCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(availableRoles));
    }
}
