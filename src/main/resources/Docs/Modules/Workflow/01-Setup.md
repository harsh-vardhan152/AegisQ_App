# Workflow Module Setup Guide

## 1. Prerequisites
- Authentication module completed
- Content module completed
- PostgreSQL database
- Redis for state management (optional)

## 2. Dependencies
Add to pom.xml:
```xml
<dependencies>
    <!-- State Machine -->
    <dependency>
        <groupId>org.springframework.statemachine</groupId>
        <artifactId>spring-statemachine-core</artifactId>
        <version>3.2.0</version>
    </dependency>
    
    <!-- Quartz Scheduler -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-quartz</artifactId>
    </dependency>
    
    <!-- Redis -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    
    <!-- Workflow Engine -->
    <dependency>
        <groupId>org.camunda.bpm.springboot</groupId>
        <artifactId>camunda-bpm-spring-boot-starter</artifactId>
        <version>7.17.0</version>
    </dependency>
</dependencies>
```

## 3. Database Schema
```sql
-- Workflow States
CREATE TABLE workflow_states (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    current_state VARCHAR(50),
    previous_state VARCHAR(50),
    transition_date TIMESTAMP,
    created_at TIMESTAMP
);

-- Review Tasks
CREATE TABLE review_tasks (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    reviewer_id UUID REFERENCES users(id),
    status VARCHAR(50),
    due_date TIMESTAMP,
    comments TEXT,
    created_at TIMESTAMP
);

-- Approval Chain
CREATE TABLE approval_chain (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    step_number INTEGER,
    approver_role VARCHAR(50),
    approver_id UUID REFERENCES users(id),
    status VARCHAR(50),
    created_at TIMESTAMP
);

-- Workflow History
CREATE TABLE workflow_history (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    from_state VARCHAR(50),
    to_state VARCHAR(50),
    actor_id UUID REFERENCES users(id),
    comments TEXT,
    created_at TIMESTAMP
);
```

## 4. Configuration Steps

### 4.1. Application Properties
```properties
# Workflow Configuration
workflow.default.review.timeout=48h
workflow.auto.publish=false
workflow.notification.enabled=true

# State Machine
spring.statemachine.persist=true
spring.statemachine.redis.repository.enabled=true

# Quartz
spring.quartz.job-store-type=jdbc
spring.quartz.properties.org.quartz.jobStore.isClustered=true
```

### 4.2. Redis Configuration (Optional)
```properties
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.database=0
```

## 5. Implementation Checklist

### 5.1. Core Components
- [ ] State machine configuration
- [ ] Workflow service
- [ ] Review management
- [ ] Approval chains
- [ ] Notification service

### 5.2. Integration Points
- [ ] Content module hooks
- [ ] User notifications
- [ ] Analytics tracking
- [ ] AI integration

### 5.3. Supporting Features
- [ ] Task scheduling
- [ ] SLA monitoring
- [ ] Reporting system
- [ ] Audit logging

## 6. Required Environment Variables
```bash
WORKFLOW_ENGINE_URL=http://localhost:8080/engine-rest
NOTIFICATION_SERVICE_URL=http://localhost:8085
REDIS_HOST=localhost
REDIS_PASSWORD=your-redis-password
```

## 7. Initialization Steps
1. Create database schema
2. Configure state machine
3. Set up workflow rules
4. Initialize approval chains
5. Configure notifications
6. Set up monitoring
