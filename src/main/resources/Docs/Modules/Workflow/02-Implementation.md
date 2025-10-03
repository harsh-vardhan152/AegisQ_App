# Workflow Module Implementation Guide

## 1. State Machine Implementation

### 1.1. State Configuration
```java
@Configuration
@EnableStateMachineFactory
public class WorkflowStateMachineConfig 
    extends StateMachineConfigurerAdapter<WorkflowState, WorkflowEvent> {
    
    @Override
    public void configure(StateMachineStateConfigurer<WorkflowState, WorkflowEvent> states)
            throws Exception {
        states
            .withStates()
            .initial(WorkflowState.DRAFT)
            .state(WorkflowState.IN_REVIEW)
            .state(WorkflowState.REVIEW_COMPLETE)
            .state(WorkflowState.PENDING_APPROVAL)
            .state(WorkflowState.APPROVED)
            .state(WorkflowState.SCHEDULED)
            .state(WorkflowState.PUBLISHED)
            .end(WorkflowState.ARCHIVED);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<WorkflowState, WorkflowEvent> transitions)
            throws Exception {
        transitions
            .withExternal()
                .source(WorkflowState.DRAFT)
                .target(WorkflowState.IN_REVIEW)
                .event(WorkflowEvent.SUBMIT_FOR_REVIEW)
                .guard(submissionGuard())
                .action(submissionAction())
            .and()
            .withExternal()
                .source(WorkflowState.IN_REVIEW)
                .target(WorkflowState.REVIEW_COMPLETE)
                .event(WorkflowEvent.COMPLETE_REVIEW)
                .guard(reviewCompleteGuard())
            // Additional transitions
    }
}
```

### 1.2. State Machine Service
```java
@Service
@Transactional
public class WorkflowStateMachineService {
    private final StateMachineFactory<WorkflowState, WorkflowEvent> factory;
    private final StateMachinePersister<WorkflowState, WorkflowEvent, String> persister;

    public StateMachine<WorkflowState, WorkflowEvent> getStateMachine(String articleId) {
        StateMachine<WorkflowState, WorkflowEvent> machine = factory.getStateMachine(articleId);
        try {
            return persister.restore(machine, articleId);
        } catch (Exception e) {
            throw new WorkflowException("Failed to load state machine", e);
        }
    }

    public boolean sendEvent(String articleId, WorkflowEvent event, Map<String, Object> variables) {
        StateMachine<WorkflowState, WorkflowEvent> machine = getStateMachine(articleId);
        machine.getExtendedState().getVariables().putAll(variables);
        
        return machine.sendEvent(event);
    }
}
```

## 2. Review Management

### 2.1. Review Service
```java
@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final NotificationService notificationService;
    private final WorkflowStateMachineService workflowService;

    public Review assignReview(UUID articleId, UUID reviewerId) {
        Review review = new Review();
        review.setArticleId(articleId);
        review.setReviewerId(reviewerId);
        review.setStatus(ReviewStatus.PENDING);
        review.setDueDate(calculateDueDate());

        Review saved = reviewRepository.save(review);
        notificationService.notifyReviewAssigned(saved);
        
        return saved;
    }

    public Review submitReview(UUID reviewId, ReviewSubmission submission) {
        Review review = findReview(reviewId);
        validateReviewSubmission(review, submission);

        review.setStatus(ReviewStatus.COMPLETED);
        review.setComments(submission.getComments());
        review.setCompletedAt(LocalDateTime.now());

        Review completed = reviewRepository.save(review);
        checkAllReviewsComplete(completed.getArticleId());
        
        return completed;
    }

    private void checkAllReviewsComplete(UUID articleId) {
        List<Review> reviews = reviewRepository.findByArticleId(articleId);
        boolean allComplete = reviews.stream()
            .allMatch(r -> r.getStatus() == ReviewStatus.COMPLETED);

        if (allComplete) {
            workflowService.sendEvent(
                articleId.toString(),
                WorkflowEvent.COMPLETE_REVIEW,
                Collections.emptyMap()
            );
        }
    }
}
```

### 2.2. Approval Service
```java
@Service
public class ApprovalService {
    private final ApprovalChainRepository approvalChainRepository;
    private final WorkflowStateMachineService workflowService;

    public ApprovalChain createApprovalChain(UUID articleId) {
        List<ApprovalStep> steps = generateApprovalSteps(articleId);
        return approvalChainRepository.save(new ApprovalChain(articleId, steps));
    }

    public ApprovalStep approve(UUID stepId, ApprovalDecision decision) {
        ApprovalStep step = findStep(stepId);
        validateApprovalDecision(step, decision);

        step.setStatus(ApprovalStatus.APPROVED);
        step.setDecision(decision);
        step.setCompletedAt(LocalDateTime.now());

        ApprovalStep approved = saveStep(step);
        checkApprovalChainComplete(approved.getChainId());
        
        return approved;
    }

    private void checkApprovalChainComplete(UUID chainId) {
        ApprovalChain chain = findChain(chainId);
        boolean allApproved = chain.getSteps().stream()
            .allMatch(s -> s.getStatus() == ApprovalStatus.APPROVED);

        if (allApproved) {
            workflowService.sendEvent(
                chain.getArticleId().toString(),
                WorkflowEvent.APPROVE,
                Collections.emptyMap()
            );
        }
    }
}
```

## 3. Notification System

### 3.1. Notification Service
```java
@Service
public class WorkflowNotificationService {
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final SlackService slackService;

    public void notifyReviewAssigned(Review review) {
        User reviewer = userService.findById(review.getReviewerId());
        Article article = articleService.findById(review.getArticleId());

        NotificationTemplate template = templates.get(NotificationType.REVIEW_ASSIGNED);
        Map<String, Object> variables = createTemplateVariables(reviewer, article);

        sendNotifications(reviewer, template, variables);
    }

    private void sendNotifications(User user, NotificationTemplate template, Map<String, Object> variables) {
        // Email notification
        if (user.isEmailNotificationsEnabled()) {
            emailService.sendTemplatedEmail(
                user.getEmail(),
                template.getEmailSubject(),
                template.getEmailTemplate(),
                variables
            );
        }

        // Slack notification
        if (user.isSlackNotificationsEnabled()) {
            slackService.sendMessage(
                user.getSlackId(),
                template.getSlackTemplate(),
                variables
            );
        }
    }
}
```

## 4. SLA Monitoring

### 4.1. SLA Service
```java
@Service
public class SLAMonitoringService {
    private final ReviewRepository reviewRepository;
    private final NotificationService notificationService;

    @Scheduled(fixedRate = 3600000) // Every hour
    public void checkReviewSLAs() {
        List<Review> overdueReviews = reviewRepository
            .findOverdueReviews(LocalDateTime.now());

        for (Review review : overdueReviews) {
            handleOverdueReview(review);
        }
    }

    private void handleOverdueReview(Review review) {
        notificationService.notifyReviewOverdue(review);
        escalateIfNeeded(review);
    }

    private void escalateIfNeeded(Review review) {
        if (review.getDueDate()
            .plusDays(configurationType.getEscalationDays())
            .isBefore(LocalDateTime.now())) {
            workflowService.escalateReview(review);
        }
    }
}
```

## 5. Audit System

### 5.1. Audit Service
```java
@Service
public class WorkflowAuditService {
    private final WorkflowHistoryRepository historyRepository;

    public void logStateTransition(
        UUID articleId,
        WorkflowState fromState,
        WorkflowState toState,
        UUID actorId,
        String comments
    ) {
        WorkflowHistory history = new WorkflowHistory();
        history.setArticleId(articleId);
        history.setFromState(fromState);
        history.setToState(toState);
        history.setActorId(actorId);
        history.setComments(comments);
        history.setCreatedAt(LocalDateTime.now());

        historyRepository.save(history);
    }

    public List<WorkflowHistory> getArticleHistory(UUID articleId) {
        return historyRepository.findByArticleIdOrderByCreatedAtDesc(articleId);
    }
}
```
