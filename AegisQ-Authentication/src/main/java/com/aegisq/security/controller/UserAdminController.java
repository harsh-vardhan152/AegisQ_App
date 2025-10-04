package com.aegisq.security.controller;

import com.aegisq.security.dto.ApiResponse;
import com.aegisq.security.dto.UserSummary;
import com.aegisq.security.entity.User;
import com.aegisq.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
public class UserAdminController {

    private final UserRepository userRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ResponseEntity<ApiResponse<List<UserSummary>>> listUsers() {
        List<User> users = userRepository.findAll();
        List<UserSummary> summaries = users.stream().map(u -> UserSummary.builder()
                .id(u.getId())
                .email(u.getEmail())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .roles(u.getRoles())
                .build()).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(summaries));
    }
}

