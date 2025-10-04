package com.aegisq.controller;


import com.aegisq.security.dto.AuthResponse;
import com.aegisq.security.dto.LoginRequest;
import com.aegisq.security.dto.SignupRequest;
import com.aegisq.security.dto.RefreshRequest;

import com.aegisq.security.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.ok(authenticationService.signup(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authenticationService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authenticationService.refresh(request.getRefreshToken()));
    }

    @GetMapping("/test")
    public ResponseEntity<String> testPublic() {
        return ResponseEntity.ok("Public endpoint is working!");
    }

    @GetMapping("/secure/test")
    public ResponseEntity<String> testSecure() {
        return ResponseEntity.ok("Secure endpoint is working - you are authenticated!");
    }
}
