# Authentication Module

## Overview
The Authentication module handles user identity management, access control, and security features of the AegisQ platform.

## Key Features
- User registration and authentication
- JWT-based authentication
- Role-based access control (RBAC)
- Admin notification system for new user registrations
- Role management system
- Refresh token mechanism
- Password encryption and security

## Architecture
### Components
- UserService
- AuthenticationService
- JWTService
- RoleManagementService
- NotificationService
- SecurityConfig

### Database Schema
```sql
CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    enabled BOOLEAN DEFAULT true,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE roles (
    id UUID PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE user_roles (
    user_id UUID REFERENCES users(id),
    role_id UUID REFERENCES roles(id),
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE admin_notifications (
    id UUID PRIMARY KEY,
    message VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    target_user_id UUID REFERENCES users(id),
    read BOOLEAN DEFAULT false,
    created_at TIMESTAMP
);

CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    token VARCHAR(255) UNIQUE NOT NULL,
    expires_at TIMESTAMP,
    created_at TIMESTAMP
);
```

## API Endpoints

### 1. User Registration
```http
POST /api/v1/auth/signup
```
#### Request
```json
{
    "email": "user@example.com",
    "password": "securePassword123",
    "firstName": "John",
    "lastName": "Doe"
}
```
#### Response
```json
{
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
    "tokenType": "Bearer"
}
```

### 2. User Login
```http
POST /api/v1/auth/login
```
#### Request
```json
{
    "email": "user@example.com",
    "password": "securePassword123"
}
```
#### Response
```json
{
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
    "tokenType": "Bearer"
}
```

### 3. Role Management
```http
PUT /api/v1/admin/roles/{userId}
```
#### Request
```json
{
    "roles": ["ADMIN", "USER"]
}
```
#### Response
```json
{
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "roles": ["ADMIN", "USER"],
    "updatedAt": "2025-10-04T12:00:00Z"
}
```

### 4. Admin Notifications
```http
GET /api/v1/admin/notifications/pending
```
#### Response
```json
{
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "message": "New user registration requires role review",
    "type": "NEW_USER_REGISTRATION",
    "targetUserId": "660e8400-e29b-41d4-a716-446655440000",
    "read": false,
    "createdAt": "2025-10-04T12:00:00Z"
}
```

## Implementation Guide

### Default Role Assignment
- New users are automatically assigned the `USER` role during registration
- Role modifications can only be performed by `SUPER_ADMIN` and `ADMIN` users
- `SUPER_ADMIN` can modify all roles
- `ADMIN` can modify all roles except `SUPER_ADMIN`

### Notification System
1. When a new user registers:
   - System creates a notification for admins
   - Default role (USER) is assigned
2. When admin updates user roles:
   - Related notification is automatically marked as read
   - User's roles are updated in the database

### Security Considerations
- Passwords are encrypted using BCrypt
- JWT tokens have a configurable expiration time
- Refresh tokens are rotated for security
- Role-based access control is enforced at endpoint level
- CORS and CSRF protection enabled

## Module Integration Guide

To integrate the Authentication module into a new project:

1. Dependencies Setup:
```xml
<dependencies>
    <dependency>
        <groupId>com.aegisq</groupId>
        <artifactId>aegisq-authentication</artifactId>
        <version>${project.version}</version>
    </dependency>
</dependencies>
```

2. Configuration:
```properties
aegisq.auth.jwt.secret=${JWT_SECRET}
aegisq.auth.jwt.expiration=86400000
aegisq.auth.allowed-origins=http://localhost:3000
```

3. Enable the module:
```java
@Import(AuthenticationModuleConfig.class)
public class YourApplication {
    // Your application configuration
}
```
