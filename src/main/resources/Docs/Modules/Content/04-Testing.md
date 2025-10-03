# Content Module Testing Guide

## 1. Unit Testing

### 1.1. Article Service Tests
```java
@SpringBootTest
class ArticleServiceTest {
    @Autowired
    private ArticleService articleService;
    
    @MockBean
    private SearchService searchService;
    
    @Test
    void whenCreateArticle_thenArticleIsSaved() {
        // Test implementation
        ArticleCreateDTO dto = new ArticleCreateDTO(
            "Test Title",
            "Test Content",
            List.of("tag1", "tag2")
        );
        
        Article article = articleService.createArticle(dto, testUser);
        
        assertThat(article).isNotNull();
        assertThat(article.getTitle()).isEqualTo("Test Title");
        assertThat(article.getStatus()).isEqualTo(ArticleStatus.DRAFT);
    }
    
    @Test
    void whenUpdateArticle_thenVersionIsCreated() {
        // Test implementation
    }
}
```

### 1.2. Media Service Tests
```java
@SpringBootTest
class MediaServiceTest {
    @Autowired
    private MediaService mediaService;
    
    @MockBean
    private AmazonS3 s3Client;
    
    @Test
    void whenUploadMedia_thenUrlIsReturned() {
        // Test implementation
    }
}
```

## 2. Integration Testing

### 2.1. Content API Tests
```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ContentApiIntegrationTest {
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void whenCreateArticle_thenArticleIsAccessible() {
        // Test implementation
    }
    
    @Test
    void whenSearchArticles_thenResultsAreReturned() {
        // Test implementation
    }
}
```

### 2.2. Search Integration Tests
```java
@SpringBootTest
class SearchIntegrationTest {
    @Autowired
    private SearchService searchService;
    
    @Autowired
    private ArticleService articleService;
    
    @Test
    void whenArticleCreated_thenItIsSearchable() {
        // Test implementation
    }
}
```

## 3. Performance Testing

### 3.1. Load Testing Configuration
```java
@Configuration
public class LoadTestConfig {
    @Bean
    public LoadTestPlan articleCreationLoadTest() {
        return LoadTestPlan.builder()
            .threads(10)
            .rampUpPeriod(Duration.ofSeconds(30))
            .holdPeriod(Duration.ofMinutes(5))
            .build();
    }
}
```

### 3.2. Performance Test Cases
```java
@PerformanceTest
class ContentPerformanceTest {
    @Test
    void testArticleCreationPerformance() {
        // Test implementation
    }
    
    @Test
    void testSearchPerformance() {
        // Test implementation
    }
}
```

## 4. Security Testing

### 4.1. Authorization Tests
```java
@SpringBootTest
class ContentSecurityTest {
    @Autowired
    private ArticleService articleService;
    
    @Test
    void whenUnauthorizedUser_thenAccessDenied() {
        // Test implementation
    }
    
    @Test
    void whenAuthorizedUser_thenCanAccessContent() {
        // Test implementation
    }
}
```

### 4.2. Input Validation Tests
```java
@SpringBootTest
class ContentValidationTest {
    @Autowired
    private ArticleValidator validator;
    
    @Test
    void whenInvalidInput_thenValidationFails() {
        // Test implementation
    }
}
```

## 5. End-to-End Testing

### 5.1. Content Workflow Tests
```java
@SpringBootTest
class ContentWorkflowE2ETest {
    @Test
    void testCompleteArticleLifecycle() {
        // 1. Create article
        // 2. Update content
        // 3. Submit for review
        // 4. Approve and publish
        // 5. Verify publication
    }
}
```

### 5.2. Media Handling Tests
```java
@SpringBootTest
class MediaHandlingE2ETest {
    @Test
    void testMediaUploadAndProcessing() {
        // 1. Upload media
        // 2. Process media
        // 3. Verify storage
        // 4. Verify retrieval
    }
}
```

## 6. Test Data Management

### 6.1. Test Data Setup
```java
@TestConfiguration
public class TestDataConfig {
    @Bean
    public TestDataLoader testDataLoader() {
        return new TestDataLoader();
    }
}
```

### 6.2. Database Cleanup
```java
@Component
public class TestDatabaseCleaner {
    @Autowired
    private EntityManager entityManager;
    
    @Transactional
    public void cleanDatabase() {
        // Implementation
    }
}
