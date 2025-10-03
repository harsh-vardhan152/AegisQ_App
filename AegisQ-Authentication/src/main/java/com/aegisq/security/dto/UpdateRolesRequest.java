package com.aegisq.security.dto;

import com.aegisq.security.entity.UserRole;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.Set;

@Data
public class UpdateRolesRequest {
    @NotEmpty(message = "Roles cannot be empty")
    private Set<UserRole> roles;
}
