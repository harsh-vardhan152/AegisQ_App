package com.aegisq.security.dto;

import com.aegisq.security.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummary {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private Set<UserRole> roles;
}

