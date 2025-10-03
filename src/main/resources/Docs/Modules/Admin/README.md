# Admin Module

## Overview
The Admin Module provides comprehensive platform management capabilities, including user management, content oversight, system configuration, and monitoring tools for the AegisQ platform.

## Architecture
### Components
- UserManager
- ContentModerator
- SystemConfigService
- AuditLogger
- MonitoringService
- PermissionManager

### Database Schema
```sql
CREATE TABLE system_configs (
    id UUID PRIMARY KEY,
    config_key VARCHAR(100) UNIQUE,
    config_value JSONB,
    environment VARCHAR(50),
    updated_by UUID REFERENCES users(id),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    action VARCHAR(100),
    entity_type VARCHAR(50),
    entity_id UUID,
    changes JSONB,
    ip_address VARCHAR(45),
    created_at TIMESTAMP
);

CREATE TABLE permissions (
    id UUID PRIMARY KEY,
    role_id UUID REFERENCES roles(id),
    resource VARCHAR(100),
    action VARCHAR(50),
    conditions JSONB,
    created_at TIMESTAMP
);

CREATE TABLE monitoring_alerts (
    id UUID PRIMARY KEY,
    type VARCHAR(50),
    severity VARCHAR(20),
    message TEXT,
    status VARCHAR(50),
    metadata JSONB,
    created_at TIMESTAMP,
    resolved_at TIMESTAMP
);
```

## API Endpoints

### 1. User Management
```http
GET /api/v1/admin/users
```
#### Query Parameters
- `page`: Page number
- `size`: Page size
- `role`: Filter by role
- `status`: Filter by status

#### Response
```json
{
    "total": 150,
    "page": 1,
    "size": 10,
    "users": [
        {
            "id": "550e8400-e29b-41d4-a716-446655440000",
            "email": "john.doe@example.com",
            "fullName": "John Doe",
            "role": "EDITOR",
            "status": "ACTIVE",
            "lastLogin": "2025-09-30T14:00:00Z",
            "metadata": {
                "department": "Content",
                "location": "New York"
            }
        }
    ]
}
```

### 2. System Configuration
```http
PUT /api/v1/admin/config
```
#### Request
```json
{
    "category": "PUBLISHING",
    "configs": {
        "defaultReviewers": 2,
        "autoPublishEnabled": true,
        "publishingDelay": 300,
        "notificationSettings": {
            "email": true,
            "slack": true
        }
    }
}
```
#### Response
```json
{
    "status": "UPDATED",
    "timestamp": "2025-09-30T16:30:00Z",
    "configs": {
        "defaultReviewers": 2,
        "autoPublishEnabled": true,
        "publishingDelay": 300,
        "notificationSettings": {
            "email": true,
            "slack": true
        }
    },
    "audit": {
        "updatedBy": "Admin User",
        "previousValues": {
            "defaultReviewers": 1,
            "autoPublishEnabled": false
        }
    }
}
```

### 3. Content Moderation
```http
POST /api/v1/admin/moderation/review
```
#### Request
```json
{
    "articleId": "550e8400-e29b-41d4-a716-446655440000",
    "action": "FLAG",
    "reason": "Potential copyright violation",
    "severity": "HIGH",
    "notification": {
        "notifyAuthor": true,
        "message": "Content requires review for copyright compliance"
    }
}
```
#### Response
```json
{
    "moderationId": "dd0e8400-e29b-41d4-a716-446655440000",
    "status": "FLAGGED",
    "article": {
        "id": "550e8400-e29b-41d4-a716-446655440000",
        "title": "AI in Publishing",
        "author": "John Doe"
    },
    "actions": [
        {
            "type": "NOTIFICATION_SENT",
            "timestamp": "2025-09-30T16:35:00Z"
        },
        {
            "type": "CONTENT_FLAGGED",
            "timestamp": "2025-09-30T16:35:00Z"
        }
    ]
}
```

### 4. System Monitoring
```http
GET /api/v1/admin/monitoring/health
```
#### Response
```json
{
    "status": "HEALTHY",
    "timestamp": "2025-09-30T16:40:00Z",
    "services": {
        "database": {
            "status": "UP",
            "responseTime": 50,
            "connections": 25
        },
        "cache": {
            "status": "UP",
            "hitRate": 0.95,
            "size": "2.5GB"
        },
        "storage": {
            "status": "UP",
            "usage": "75%",
            "available": "250GB"
        }
    },
    "metrics": {
        "activeUsers": 1250,
        "requestsPerMinute": 350,
        "averageResponseTime": 120
    },
    "alerts": [
        {
            "type": "HIGH_LOAD",
            "severity": "WARNING",
            "message": "High CPU usage detected",
            "timestamp": "2025-09-30T16:39:00Z"
        }
    ]
}
```

## Administrative Features

### User Management
- Create/Edit/Delete users
- Role assignment
- Permission management
- Activity monitoring
- Access control

### Content Moderation
- Content review queue
- Flagging system
- Automated content scanning
- Moderation history
- Action templates

### System Configuration
- Environment settings
- Feature toggles
- Integration settings
- Notification rules
- Workflow configuration

### Monitoring & Alerts
- System health
- Performance metrics
- Error tracking
- Resource usage
- Alert configuration

## Security Features
### Access Control
```java
@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
    // Admin endpoints implementation
}
```

### Audit Logging
```java
@Aspect
@Component
public class AuditLogger {
    @Around("@annotation(Audited)")
    public Object logAudit(ProceedingJoinPoint joinPoint) {
        // Audit logging implementation
    }
}
```

## Dependencies
```xml
<dependencies>
    <!-- Admin UI -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-admin-client</artifactId>
        <version>2.7.3</version>
    </dependency>
    
    <!-- Monitoring -->
    <dependency>
        <groupId>io.micrometer</groupId>
        <artifactId>micrometer-registry-prometheus</artifactId>
        <version>1.9.0</version>
    </dependency>
    
    <!-- Security -->
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-oauth2-resource-server</artifactId>
    </dependency>
    
    <!-- Audit -->
    <dependency>
        <groupId>org.hibernate</groupId>
        <artifactId>hibernate-envers</artifactId>
        <version>5.6.10.Final</version>
    </dependency>
</dependencies>
```
