# Workflow Module

## Overview
The Workflow Module manages the content lifecycle from creation to publication, including review processes, approvals, and state transitions within the AegisQ platform.

## Architecture
### Components
- WorkflowEngine
- StateManager
- ReviewService
- NotificationService
- TaskScheduler
- ApprovalManager

### Database Schema
```sql
CREATE TABLE workflow_states (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    current_state VARCHAR(50),
    previous_state VARCHAR(50),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE reviews (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    reviewer_id UUID REFERENCES users(id),
    status VARCHAR(50),
    comments TEXT,
    created_at TIMESTAMP,
    completed_at TIMESTAMP
);

CREATE TABLE approval_chains (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    approver_order INTEGER,
    approver_id UUID REFERENCES users(id),
    status VARCHAR(50),
    created_at TIMESTAMP
);

CREATE TABLE workflow_history (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    action VARCHAR(100),
    actor_id UUID REFERENCES users(id),
    state_from VARCHAR(50),
    state_to VARCHAR(50),
    comments TEXT,
    created_at TIMESTAMP
);
```

## State Machine
### States
1. DRAFT
2. IN_REVIEW
3. REVIEW_COMPLETE
4. PENDING_APPROVAL
5. APPROVED
6. SCHEDULED
7. PUBLISHED
8. ARCHIVED

### Transitions
```mermaid
graph TD
    DRAFT --> IN_REVIEW
    IN_REVIEW --> REVIEW_COMPLETE
    IN_REVIEW --> DRAFT
    REVIEW_COMPLETE --> PENDING_APPROVAL
    REVIEW_COMPLETE --> DRAFT
    PENDING_APPROVAL --> APPROVED
    PENDING_APPROVAL --> DRAFT
    APPROVED --> SCHEDULED
    APPROVED --> PUBLISHED
    SCHEDULED --> PUBLISHED
    PUBLISHED --> ARCHIVED
```

## API Endpoints

### 1. Submit for Review
```http
POST /api/v1/workflow/articles/{articleId}/submit
```
#### Request
```json
{
    "reviewers": [
        "550e8400-e29b-41d4-a716-446655440000"
    ],
    "comments": "Ready for initial review",
    "notifyReviewers": true
}
```
#### Response
```json
{
    "workflowId": "990e8400-e29b-41d4-a716-446655440000",
    "articleId": "550e8400-e29b-41d4-a716-446655440000",
    "status": "IN_REVIEW",
    "reviewers": [
        {
            "userId": "550e8400-e29b-41d4-a716-446655440000",
            "name": "Jane Smith",
            "status": "PENDING"
        }
    ],
    "submittedAt": "2025-09-30T14:00:00Z"
}
```

### 2. Review Article
```http
POST /api/v1/workflow/reviews/{reviewId}/complete
```
#### Request
```json
{
    "decision": "APPROVED",
    "comments": "Content looks good, ready for publishing",
    "suggestions": [
        {
            "type": "MINOR",
            "content": "Consider adding more examples in section 3"
        }
    ]
}
```
#### Response
```json
{
    "reviewId": "770e8400-e29b-41d4-a716-446655440000",
    "articleId": "550e8400-e29b-41d4-a716-446655440000",
    "reviewer": {
        "id": "550e8400-e29b-41d4-a716-446655440000",
        "name": "Jane Smith"
    },
    "status": "COMPLETED",
    "completedAt": "2025-09-30T15:00:00Z",
    "nextAction": "PENDING_APPROVAL"
}
```

### 3. Get Workflow Status
```http
GET /api/v1/workflow/articles/{articleId}/status
```
#### Response
```json
{
    "articleId": "550e8400-e29b-41d4-a716-446655440000",
    "currentState": "IN_REVIEW",
    "workflowHistory": [
        {
            "action": "SUBMIT_FOR_REVIEW",
            "actor": "John Doe",
            "timestamp": "2025-09-30T14:00:00Z",
            "stateFrom": "DRAFT",
            "stateTo": "IN_REVIEW"
        }
    ],
    "pendingActions": [
        {
            "type": "REVIEW",
            "assignee": "Jane Smith",
            "dueDate": "2025-10-01T14:00:00Z"
        }
    ]
}
```

### 4. Schedule Publication
```http
POST /api/v1/workflow/articles/{articleId}/schedule
```
#### Request
```json
{
    "publishDate": "2025-10-01T09:00:00Z",
    "channels": ["WEB", "SOCIAL_MEDIA"],
    "notification": {
        "notify": true,
        "recipients": ["EDITORS", "STAKEHOLDERS"]
    }
}
```
#### Response
```json
{
    "articleId": "550e8400-e29b-41d4-a716-446655440000",
    "scheduledAt": "2025-10-01T09:00:00Z",
    "status": "SCHEDULED",
    "channels": ["WEB", "SOCIAL_MEDIA"],
    "notifications": {
        "scheduled": true,
        "recipientCount": 5
    }
}
```

## Workflow Rules Engine
```java
@Component
public class WorkflowRulesEngine {
    // Rules configuration for state transitions
    private Map<String, TransitionRule> stateTransitionRules;
    
    // Methods for evaluating and applying rules
    public boolean canTransition(String fromState, String toState, Context context);
    public void applyTransition(String fromState, String toState, Context context);
}
```

## Event System
### Published Events
- WorkflowStateChangedEvent
- ReviewCompletedEvent
- ApprovalGrantedEvent
- PublicationScheduledEvent
- ArticlePublishedEvent

## Dependencies
```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.statemachine</groupId>
        <artifactId>spring-statemachine-core</artifactId>
        <version>3.2.0</version>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-quartz</artifactId>
    </dependency>
    <dependency>
        <groupId>org.drools</groupId>
        <artifactId>drools-core</artifactId>
        <version>8.33.0.Final</version>
    </dependency>
</dependencies>
```
