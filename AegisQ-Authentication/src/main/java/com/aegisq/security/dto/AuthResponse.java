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
public class AuthResponse {
    private String userId;
    private String email;
    private Set<UserRole> roles;
    private String accessToken;
    private String refreshToken;
    private String tokenType;
}
