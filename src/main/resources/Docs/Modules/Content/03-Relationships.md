# Content Module Relationships

## 1. Module Dependencies

### 1.1. Content -> Authentication
```mermaid
graph TD
    Article --> User[Author]
    ArticleVersion --> User[Editor]
    Comment --> User[Commenter]
```

### 1.2. Content -> Workflow
```mermaid
graph TD
    Article --> WorkflowState[Workflow State]
    Article --> ReviewTask[Review Task]
    Article --> PublishingQueue[Publishing Queue]
```

### 1.3. Content -> AI
```mermaid
graph TD
    Article --> ContentAnalysis[AI Analysis]
    Article --> SuggestionEngine[AI Suggestions]
    Article --> PlagiarismCheck[Plagiarism Detection]
```

## 2. Database Relationships

### 2.1. Core Relationships
```sql
-- Article to User (Author)
ALTER TABLE articles 
ADD CONSTRAINT fk_article_author 
FOREIGN KEY (author_id) REFERENCES users(id);

-- Article Versions to Article
ALTER TABLE article_versions 
ADD CONSTRAINT fk_version_article 
FOREIGN KEY (article_id) REFERENCES articles(id);

-- Article Tags
ALTER TABLE article_tags 
ADD CONSTRAINT fk_tag_article 
FOREIGN KEY (article_id) REFERENCES articles(id);
```

### 2.2. Extended Relationships
```sql
-- Comments
CREATE TABLE comments (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    user_id UUID REFERENCES users(id),
    content TEXT,
    created_at TIMESTAMP
);

-- Media Attachments
CREATE TABLE media_attachments (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    url VARCHAR(255),
    type VARCHAR(50),
    created_at TIMESTAMP
);
```

## 3. Service Integration Points

### 3.1. Workflow Integration
```java
@Service
public class ContentWorkflowService {
    private final WorkflowEngine workflowEngine;
    private final ArticleService articleService;
    
    public void initiateReviewProcess(UUID articleId) {
        Article article = articleService.findById(articleId);
        workflowEngine.startWorkflow(
            "CONTENT_REVIEW",
            article,
            createWorkflowContext(article)
        );
    }
    
    private WorkflowContext createWorkflowContext(Article article) {
        return WorkflowContext.builder()
            .articleId(article.getId())
            .authorId(article.getAuthor().getId())
            .priority(calculatePriority(article))
            .build();
    }
}
```

### 3.2. AI Integration
```java
@Service
public class ContentAIService {
    private final AIEngine aiEngine;
    private final ArticleService articleService;
    
    public AISuggestions getContentSuggestions(UUID articleId) {
        Article article = articleService.findById(articleId);
        return aiEngine.analyzeCContent(
            article.getContent(),
            createAIContext(article)
        );
    }
    
    private AIContext createAIContext(Article article) {
        return AIContext.builder()
            .contentType(article.getType())
            .language(article.getLanguage())
            .audience(article.getTargetAudience())
            .build();
    }
}
```

## 4. Event Flow

### 4.1. Content Creation Flow
```mermaid
sequenceDiagram
    participant Author
    participant ContentService
    participant AIService
    participant WorkflowService
    
    Author->>ContentService: Create Article
    ContentService->>AIService: Request Analysis
    AIService-->>ContentService: Content Suggestions
    ContentService->>WorkflowService: Initiate Review
    WorkflowService-->>ContentService: Workflow Started
    ContentService-->>Author: Article Created
```

### 4.2. Content Update Flow
```mermaid
sequenceDiagram
    participant Editor
    participant ContentService
    participant VersionService
    participant SearchService
    
    Editor->>ContentService: Update Article
    ContentService->>VersionService: Create Version
    ContentService->>SearchService: Update Index
    SearchService-->>ContentService: Index Updated
    ContentService-->>Editor: Update Confirmed
```

## 5. Cross-Module Events

### 5.1. Content Events
```java
public interface ContentEvent {
    @Value
    class ArticleCreated implements ContentEvent {
        UUID articleId;
        UUID authorId;
        LocalDateTime timestamp;
    }
    
    @Value
    class ArticleUpdated implements ContentEvent {
        UUID articleId;
        UUID editorId;
        LocalDateTime timestamp;
    }
    
    @Value
    class ArticlePublished implements ContentEvent {
        UUID articleId;
        UUID publisherId;
        LocalDateTime timestamp;
    }
}
```

### 5.2. Event Handlers
```java
@Component
public class ContentEventHandlers {
    private final SearchService searchService;
    private final AnalyticsService analyticsService;
    
    @EventListener
    public void handleArticleCreated(ArticleCreated event) {
        searchService.indexArticle(event.getArticleId());
        analyticsService.trackArticleCreation(event);
    }
    
    @EventListener
    public void handleArticlePublished(ArticlePublished event) {
        searchService.updateArticleStatus(event.getArticleId(), "PUBLISHED");
        analyticsService.trackArticlePublished(event);
    }
}
```

## 6. Module Boundaries

### 6.1. Public Interfaces
```java
public interface ContentFacade {
    ArticleDTO createArticle(ArticleCreateRequest request);
    ArticleDTO updateArticle(UUID id, ArticleUpdateRequest request);
    void deleteArticle(UUID id);
    ArticleDTO getArticle(UUID id);
    Page<ArticleDTO> searchArticles(ArticleSearchRequest request);
}
```

### 6.2. Internal Components
```java
@Component
class ContentFacadeImpl implements ContentFacade {
    private final ArticleService articleService;
    private final SearchService searchService;
    private final SecurityService securityService;
    
    // Implementation of public interface methods
}
