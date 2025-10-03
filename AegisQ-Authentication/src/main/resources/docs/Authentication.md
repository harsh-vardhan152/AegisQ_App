# Authentication API Documentation

## Overview
This document provides detailed information about the Authentication APIs, including endpoints, request/response formats, and integration guidelines for other modules.

## Base URL
```
/api/v1/auth
```

## Authentication Endpoints

### 1. User Registration
Register a new user in the system. By default, users are assigned the USER role.

**Endpoint:** `POST /api/v1/auth/signup`

**Request:**
```json
{
    "email": "user@example.com",
    "password": "securePassword123",
    "firstName": "John",
    "lastName": "Doe"
}
```

**Response Success (200 OK):**
```json
{
    "timestamp": "2025-10-04T10:30:00",
    "status": 200,
    "message": "Success",
    "data": {
        "userId": "550e8400-e29b-41d4-a716-446655440000",
        "email": "user@example.com",
        "accessToken": "eyJhbGciOiJIUzI1NiIs...",
        "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
        "tokenType": "Bearer"
    }
}
```

**Response Error (409 Conflict):**
```json
{
    "timestamp": "2025-10-04T10:30:00",
    "status": 409,
    "message": "Email already registered",
    "errorCode": "EMAIL_EXISTS"
}
```

### 2. User Login
Authenticate an existing user and receive access tokens.

**Endpoint:** `POST /api/v1/auth/login`

**Request:**
```json
{
    "email": "user@example.com",
    "password": "securePassword123"
}
```

**Response Success (200 OK):**
```json
{
    "timestamp": "2025-10-04T10:30:00",
    "status": 200,
    "message": "Success",
    "data": {
        "userId": "550e8400-e29b-41d4-a716-446655440000",
        "email": "user@example.com",
        "accessToken": "eyJhbGciOiJIUzI1NiIs...",
        "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
        "tokenType": "Bearer"
    }
}
```

**Response Error (401 Unauthorized):**
```json
{
    "timestamp": "2025-10-04T10:30:00",
    "status": 401,
    "message": "Invalid username or password",
    "errorCode": "INVALID_CREDENTIALS"
}
```

### 3. Token Refresh
Obtain a new access token using a refresh token.

**Endpoint:** `POST /api/v1/auth/refresh`

**Request:**
```json
{
    "refreshToken": "eyJhbGciOiJIUzI1NiIs..."
}
```

**Response Success (200 OK):**
```json
{
    "timestamp": "2025-10-04T10:30:00",
    "status": 200,
    "message": "Success",
    "data": {
        "accessToken": "eyJhbGciOiJIUzI1NiIs...",
        "tokenType": "Bearer"
    }
}
```

**Response Error (401 Unauthorized):**
```json
{
    "timestamp": "2025-10-04T10:30:00",
    "status": 401,
    "message": "Invalid or expired refresh token",
    "errorCode": "INVALID_REFRESH_TOKEN"
}
```

## Integration with Other Modules

### 1. Using Authentication in Other Modules

#### Maven Dependency
Add the Authentication module dependency to your module's `pom.xml`:
```xml
<dependency>
    <groupId>com.aegisq</groupId>
    <artifactId>aegisq-authentication</artifactId>
    <version>${project.version}</version>
</dependency>
```

#### Security Configuration
Import the Authentication module configuration in your module:
```java
@Import(AuthenticationModuleConfig.class)
@Configuration
public class YourModuleConfig {
    // Your module configuration
}
```

#### Securing Endpoints
Use Spring Security annotations to secure your endpoints:
```java
@RestController
@RequestMapping("/api/v1/your-module")
public class YourController {
    
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/resource")
    public ResponseEntity<?> getResource() {
        // Your implementation
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin-resource")
    public ResponseEntity<?> createAdminResource() {
        // Your implementation
    }
}
```

### 2. Token Validation
To validate tokens in your module:

```java
@Service
@RequiredArgsConstructor
public class YourService {
    private final JwtUtils jwtUtils;
    
    public void validateToken(String token) {
        jwtUtils.validateToken(token);
    }
}
```

### 3. Accessing User Details
Get current user details in your services:

```java
@Service
public class YourService {
    
    public UserDetails getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (UserDetails) auth.getPrincipal();
    }
}
```

### 4. Error Handling
Handle authentication errors in your module:

```java
@ControllerAdvice
public class YourExceptionHandler {
    
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied() {
        return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(ApiResponse.error(
                HttpStatus.FORBIDDEN.value(),
                "Access denied",
                "ACCESS_DENIED"
            ));
    }
}
```

## Security Best Practices

1. **Token Management:**
   - Store tokens securely (e.g., HttpOnly cookies)
   - Implement token refresh mechanism
   - Set appropriate token expiration times

2. **Request Security:**
   - Always use HTTPS in production
   - Implement CSRF protection
   - Set secure headers

3. **Error Handling:**
   - Never expose sensitive information in error messages
   - Use generic error messages for authentication failures
   - Log security events appropriately

## JWT Token Structure

```json
{
    "sub": "user@example.com",
    "roles": ["USER"],
    "iat": 1633359999,
    "exp": 1633363599
}
```
