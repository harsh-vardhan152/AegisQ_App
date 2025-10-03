# Authentication Module Relationships

## Module Dependencies

### 1. Core Dependencies
- Spring Security
- JWT Authentication
- JPA/Hibernate
- PostgreSQL

### 2. Inter-Module Dependencies

#### 2.1 User Management → Authentication
- User registration and authentication flows
- Role management
- Password encryption/verification

#### 2.2 Authentication → Content Management
- User authorization for content access
- Role-based content permissions
- Author verification

#### 2.3 Authentication → Analytics
- User session tracking
- Login activity monitoring
- Security event logging

## Event Communication

### 1. Published Events
- UserRegisteredEvent
- UserRoleUpdatedEvent
- LoginSuccessEvent
- LoginFailureEvent
- PasswordResetRequestedEvent

### 2. Consumed Events
- ContentAccessRequestEvent
- UserProfileUpdatedEvent
- SecurityPolicyUpdateEvent

## Integration Points

### 1. API Gateway Integration
```java
@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    @Override
    protected void configure(HttpSecurity http) {
        http.oauth2ResourceServer()
            .jwt()
            .jwtAuthenticationConverter(jwtAuthenticationConverter());
    }
}
```

### 2. Service Discovery Integration
```yaml
eureka:
  client:
    serviceUrl:
      defaultZone: ${EUREKA_URI:http://localhost:8761/eureka}
  instance:
    preferIpAddress: true
```

### 3. Module API Contracts

#### Authentication → Content Management
```java
public interface ContentSecurityService {
    boolean hasAccessPermission(String userId, String contentId);
    Set<String> getUserContentPermissions(String userId);
}
```

#### Authentication → Analytics
```java
public interface SecurityEventPublisher {
    void publishLoginEvent(LoginEvent event);
    void publishRoleUpdateEvent(RoleUpdateEvent event);
}
```

## Security Context Propagation

### 1. JWT Token Structure
```json
{
    "sub": "user123",
    "roles": ["USER", "AUTHOR"],
    "permissions": ["READ", "WRITE"],
    "exp": 1633359999
}
```

### 2. Cross-Module Authorization
```java
@PreAuthorize("@securityService.hasPermission(#contentId, 'EDIT')")
public void updateContent(String contentId, ContentDTO content) {
    // Implementation
}
```

## Error Handling

### 1. Security Exceptions
```java
public class SecurityException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus status;
}
```

### 2. Cross-Module Error Propagation
```java
@ControllerAdvice
public class SecurityExceptionHandler {
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ErrorResponse> handleSecurityException(SecurityException ex) {
        // Implementation
    }
}
```

## Module Extension Guide

### 1. Adding New Authentication Provider
1. Implement AuthenticationProvider interface
2. Configure in SecurityConfig
3. Add provider-specific properties
4. Update authentication flow

### 2. Adding New Role/Permission
1. Update UserRole enum
2. Add role-specific configurations
3. Update security policies
4. Update documentation

## Testing Integration Points

### 1. Security Context Tests
```java
@Test
public void whenValidToken_thenAllowAccess() {
    // Test implementation
}
```

### 2. Cross-Module Authorization Tests
```java
@Test
public void whenUserHasRole_thenAllowContentAccess() {
    // Test implementation
}
```

### 3. Event Communication Tests
```java
@Test
public void whenUserRegistered_thenPublishEvent() {
    // Test implementation
}
```
