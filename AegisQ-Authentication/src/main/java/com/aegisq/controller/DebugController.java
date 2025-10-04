package com.aegisq.controller;

import com.aegisq.security.config.JwtUtils;
import com.aegisq.security.dto.ApiResponse;
import io.jsonwebtoken.Claims;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/debug")
public class DebugController {

    private final JwtUtils jwtUtils;

    public DebugController(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    private record WhoAmIResponse(String username, List<String> authorities) {}

    @GetMapping("/whoami")
    public ResponseEntity<?> whoAmI(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Unauthenticated");
        }

        List<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new WhoAmIResponse(
                authentication.getName(),
                authorities
        ));
    }

    @PostMapping("/inspect")
    public ResponseEntity<?> inspectToken(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        if (token == null || token.isBlank()) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, "Token required in request body as 'token'", "TOKEN_REQUIRED"));
        }

        try {
            Claims claims = jwtUtils.getAllClaimsFromToken(token.trim());
            return ResponseEntity.ok(ApiResponse.success(claims));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(ApiResponse.error(401, "Invalid or expired token: " + e.getMessage(), "INVALID_TOKEN"));
        }
    }

    @GetMapping("/headers")
    public ResponseEntity<?> headers(@RequestHeader Map<String, String> headers) {
        // return headers so the caller can inspect Authorization header and others
        return ResponseEntity.ok(ApiResponse.success(headers));
    }


}
