package com.aegisq.security.service;

import com.aegisq.security.config.JwtUtils;
import com.aegisq.security.dto.AuthResponse;
import com.aegisq.security.dto.LoginRequest;
import com.aegisq.security.dto.SignupRequest;
import com.aegisq.security.entity.User;
import com.aegisq.security.entity.UserRole;
import com.aegisq.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final NotificationService notificationService;

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        log.info("Signup request for email={}", request.getEmail());
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Signup failed: email already registered={}", request.getEmail());
            throw new RuntimeException("Email already registered");
        }

        // Set default role as USER for new registrations
        Set<UserRole> defaultRoles = Collections.singleton(UserRole.USER);

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .roles(defaultRoles)
                .enabled(true)
                .accountNonLocked(true)
                .accountNonExpired(true)
                .credentialsNonExpired(true)
                .build();

        user = userRepository.save(user);
        log.info("User created with id={} email={}", user.getId(), user.getEmail());

        // Create notification for admins about new user registration
        try {
            notificationService.createNewUserNotification(user.getId());
        } catch (Exception e) {
            log.error("Failed to create admin notification for userId={}: {}", user.getId(), e.getMessage());
        }

        String accessToken = jwtUtils.generateToken(user.getEmail());
        String refreshToken = jwtUtils.generateRefreshToken(user.getEmail());
        log.debug("Generated access and refresh tokens for userId={}", user.getId());

        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .roles(defaultRoles)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email={}", request.getEmail());
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            log.warn("Bad credentials for email={}", request.getEmail());
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.error("Login failed: user not found email={}", request.getEmail());
                    return new RuntimeException("User not found");
                });

        String accessToken = jwtUtils.generateToken(user.getEmail());
        String refreshToken = jwtUtils.generateRefreshToken(user.getEmail());
        log.debug("Login successful for userId={} email={}", user.getId(), user.getEmail());

        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .roles(user.getRoles())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .build();
    }

    /**
     * Validate the provided refresh token and return new access + refresh tokens.
     */
    public AuthResponse refresh(String refreshToken) {
        log.info("Refresh token request received");
        if (refreshToken == null || refreshToken.isBlank()) {
            log.warn("Empty refresh token provided");
            throw new RuntimeException("Refresh token is required");
        }

        boolean valid = jwtUtils.validateToken(refreshToken);
        if (!valid) {
            log.warn("Invalid or expired refresh token");
            throw new RuntimeException("Invalid or expired refresh token");
        }

        String email = jwtUtils.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found for refresh token"));

        String newAccessToken = jwtUtils.generateToken(user.getEmail());
        String newRefreshToken = jwtUtils.generateRefreshToken(user.getEmail());
        log.debug("Issued new tokens for userId={}", user.getId());

        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .roles(user.getRoles())
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .build();
    }
}
