# Role Management Documentation

## Overview
The AegisQ platform implements a hierarchical role-based access control (RBAC) system with the following roles:

### Role Hierarchy
1. SUPER_ADMIN
   - Highest level of access
   - Can manage all roles including other SUPER_ADMINs
   - Cannot remove last SUPER_ADMIN from system

2. ADMIN
   - Can manage all roles except SUPER_ADMIN
   - Can create/modify users with roles below ADMIN

3. SOFTWARE_ENGINEER
   - Technical role for development tasks
   - Access to technical features

4. SENIOR_PUBLISHER
   - Advanced publishing capabilities
   - Can approve other publishers' work

5. PUBLISHER
   - Basic publishing capabilities
   - Content creation and management

## Role Management APIs

### Update User Roles
```http
PUT /api/v1/admin/roles/users/{userId}
Authorization: Bearer {jwt-token}
Content-Type: application/json

{
    "roles": ["ADMIN", "SOFTWARE_ENGINEER"]
}

Response (200 OK):
{
    "id": "user-uuid",
    "email": "user@example.com",
    "roles": ["ADMIN", "SOFTWARE_ENGINEER"],
    "firstName": "John",
    "lastName": "Doe"
}
```

### Get Available Roles
```http
GET /api/v1/admin/roles/available
Authorization: Bearer {jwt-token}

Response (200 OK):
["ADMIN", "SOFTWARE_ENGINEER", "PUBLISHER", "SENIOR_PUBLISHER"]
```

## Role Permissions Matrix

| Action                    | SUPER_ADMIN | ADMIN | SOFTWARE_ENGINEER | SENIOR_PUBLISHER | PUBLISHER |
|--------------------------|-------------|-------|-------------------|------------------|-----------|
| Manage SUPER_ADMIN       | ✓           | ✗     | ✗                 | ✗                | ✗         |
| Manage other roles       | ✓           | ✓     | ✗                 | ✗                | ✗         |
| Create users             | ✓           | ✓     | ✗                 | ✗                | ✗         |
| View all users           | ✓           | ✓     | ✗                 | ✗                | ✗         |
| Modify system settings   | ✓           | ✓     | ✗                 | ✗                | ✗         |

## Adding New Roles
To add new roles in the future:

1. Update the UserRole enum:
```java
public enum UserRole {
    SUPER_ADMIN,
    ADMIN,
    SOFTWARE_ENGINEER,
    PUBLISHER,
    SENIOR_PUBLISHER,
    NEW_ROLE;  // Add new role here
}
```

2. Update permission checks in RoleManagementService
3. Add new role to the available roles set in getAvailableRoles()
4. Update documentation and role matrix

## Security Considerations

### Role Assignment Rules
1. System must always have at least one SUPER_ADMIN
2. Only SUPER_ADMIN can create another SUPER_ADMIN
3. ADMIN cannot modify SUPER_ADMIN roles
4. Role changes are audited (created_by, updated_by)

### Implementation Guidelines
1. Use @PreAuthorize annotations for role-based access control
2. Validate role changes through RoleManagementService
3. Implement proper error handling for insufficient privileges
4. Maintain audit trail for role changes

## Database Schema
```sql
-- User Roles Junction Table
CREATE TABLE user_roles (
    user_id UUID REFERENCES users(id),
    role VARCHAR(50),
    PRIMARY KEY (user_id, role)
);

-- Audit Fields in Users Table
ALTER TABLE users ADD COLUMN created_by UUID REFERENCES users(id);
ALTER TABLE users ADD COLUMN updated_by UUID REFERENCES users(id);
```

## Error Handling
Common error scenarios:
- Attempting to remove last SUPER_ADMIN
- Insufficient privileges for role modification
- Invalid role combinations
- Non-existent user

Error Response Example:
```json
{
    "timestamp": "2025-10-03T16:00:00Z",
    "status": 403,
    "error": "Forbidden",
    "message": "Insufficient privileges to modify user roles",
    "path": "/api/v1/admin/roles/users/123"
}
```

## Integration with Other Modules
To integrate role-based access control in new modules:

1. Use Security Annotations:
```java
@PreAuthorize("hasRole('SUPER_ADMIN')")
public void superAdminOnlyMethod() {
    // Implementation
}

@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
public void adminLevelMethod() {
    // Implementation
}
```

2. Check Permissions Programmatically:
```java
@Autowired
private RoleManagementService roleManagementService;

public void someMethod() {
    User currentUser = roleManagementService.getCurrentUser();
    if (roleManagementService.canManageRoles(currentUser)) {
        // Proceed with role management
    }
}
```

# Role Management API Documentation

## Overview
This document details the Role Management APIs, including user role assignments, admin notifications, and integration guidelines.

## Base URL
```
/api/v1/admin
```

## Role Management Endpoints

### 1. Update User Roles
Update roles for a specific user. Only accessible by SUPER_ADMIN and ADMIN users.

**Endpoint:** `PUT /api/v1/admin/roles/{userId}`

**Access:** SUPER_ADMIN, ADMIN

**Request:**
```json
{
    "roles": ["ADMIN", "USER"]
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
        "roles": ["ADMIN", "USER"],
        "updatedAt": "2025-10-04T10:30:00"
    }
}
```

**Response Error (403 Forbidden):**
```json
{
    "timestamp": "2025-10-04T10:30:00",
    "status": 403,
    "message": "Insufficient privileges to modify user roles",
    "errorCode": "INSUFFICIENT_PRIVILEGES"
}
```

### 2. Get Pending Role Notifications
Retrieve notifications for new user registrations that require role review.

**Endpoint:** `GET /api/v1/admin/notifications/pending`

**Access:** SUPER_ADMIN, ADMIN

**Response Success (200 OK):**
```json
{
    "timestamp": "2025-10-04T10:30:00",
    "status": 200,
    "message": "Success",
    "data": [
        {
            "id": "550e8400-e29b-41d4-a716-446655440000",
            "message": "New user registration requires role review",
            "type": "NEW_USER_REGISTRATION",
            "targetUserId": "660e8400-e29b-41d4-a716-446655440000",
            "read": false,
            "createdAt": "2025-10-04T10:30:00"
        }
    ]
}
```

### 3. Mark Notification as Read
Manually mark a notification as read (automatically happens when updating roles).

**Endpoint:** `PUT /api/v1/admin/notifications/{notificationId}/mark-read`

**Access:** SUPER_ADMIN, ADMIN

**Response Success (200 OK):**
```json
{
    "timestamp": "2025-10-04T10:30:00",
    "status": 200,
    "message": "Notification marked as read",
    "data": null
}
```

## Role Hierarchy and Permissions

### Available Roles
1. **SUPER_ADMIN**
   - Can manage all roles
   - Can assign SUPER_ADMIN role
   - Full system access

2. **ADMIN**
   - Can manage all roles except SUPER_ADMIN
   - Cannot modify SUPER_ADMIN users
   - Administrative access

3. **USER**
   - Default role for new registrations
   - Basic system access
   - Cannot modify roles

## Integration Guidelines

### 1. Role Checks in Services
```java
@Service
public class YourService {
    @PreAuthorize("hasRole('ADMIN')")
    public void adminOnlyMethod() {
        // Implementation
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public void adminMethod() {
        // Implementation
    }
}
```

### 2. Custom Role Validators
```java
@Component
public class RoleValidator {
    public boolean canModifyRole(UserRole currentUserRole, UserRole targetRole) {
        if (currentUserRole == UserRole.SUPER_ADMIN) {
            return true;
        }
        if (currentUserRole == UserRole.ADMIN && targetRole != UserRole.SUPER_ADMIN) {
            return true;
        }
        return false;
    }
}
```

### 3. Notification Integration
```java
@Service
@RequiredArgsConstructor
public class YourService {
    private final NotificationService notificationService;

    public void processNewUser(String userId) {
        // Your logic
        notificationService.createNewUserNotification(userId);
    }
}
```

## Role-Based Access Control (RBAC)

### 1. Method Level Security
```java
@PreAuthorize("hasRole('ADMIN') and @roleValidator.canModifyRole(#role)")
public void updateUserRole(String userId, UserRole role) {
    // Implementation
}
```

### 2. URL Pattern Security
```java
@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    @Override
    protected void configure(HttpSecurity http) {
        http.authorizeRequests()
            .antMatchers("/api/v1/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
            .antMatchers("/api/v1/user/**").hasRole("USER");
    }
}
```

## Event System

### 1. Role Update Events
```java
public class RoleUpdateEvent extends ApplicationEvent {
    private final String userId;
    private final Set<UserRole> oldRoles;
    private final Set<UserRole> newRoles;
    // Constructor and getters
}
```

### 2. Event Listeners
```java
@Component
public class RoleEventListener {
    @EventListener
    public void handleRoleUpdate(RoleUpdateEvent event) {
        // Handle role update event
    }
}
```

## Best Practices

1. **Role Assignment:**
   - Always verify role hierarchy
   - Maintain at least one SUPER_ADMIN
   - Log role changes

2. **Notification Management:**
   - Process notifications in real-time
   - Clean up old notifications
   - Track notification status

3. **Security:**
   - Validate role modifications
   - Audit role changes
   - Implement proper authorization checks

## System Initialization

### Default SUPER_ADMIN Account
The system automatically creates a SUPER_ADMIN account during first startup if none exists:

```
Email: superadmin@aegisq.com
Password: Admin@123
```

Important Security Notes:
1. Change the default password immediately after first login
2. Use this account to create additional admin users as needed
3. Do not delete all SUPER_ADMIN users as this will trigger creation of the default account again

### SUPER_ADMIN Management Guidelines
1. Maintain at least two SUPER_ADMIN accounts for redundancy
2. Rotate SUPER_ADMIN passwords regularly
3. Audit SUPER_ADMIN actions through system logs
4. Use separate ADMIN accounts for day-to-day operations
