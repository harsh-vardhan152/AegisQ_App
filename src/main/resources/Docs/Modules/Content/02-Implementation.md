# Content Module Implementation Guide

## 1. Entity Implementation

### 1.1. Article Entity
```java
@Entity
@Table(name = "articles")
public class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(unique = true, nullable = false)
    private String slug;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Enumerated(EnumType.STRING)
    private ArticleStatus status;
    
    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author;
    
    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL)
    private List<ArticleVersion> versions;
    
    @ManyToMany
    @JoinTable(
        name = "article_tags",
        joinColumns = @JoinColumn(name = "article_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags;
    
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;
}
```

### 1.2. Version Control
```java
@Entity
@Table(name = "article_versions")
public class ArticleVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "article_id")
    private Article article;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    private Integer versionNumber;
    
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    private LocalDateTime createdAt;
}
```

## 2. Service Implementation

### 2.1. Article Service
```java
@Service
@Transactional
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final ArticleVersionRepository versionRepository;
    private final SearchService searchService;
    private final MediaService mediaService;
    
    public Article createArticle(ArticleCreateDTO dto, User author) {
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setSlug(generateSlug(dto.getTitle()));
        article.setContent(dto.getContent());
        article.setAuthor(author);
        article.setStatus(ArticleStatus.DRAFT);
        
        Article saved = articleRepository.save(article);
        createVersion(saved, author);
        searchService.indexArticle(saved);
        
        return saved;
    }
    
    public Article updateArticle(UUID id, ArticleUpdateDTO dto, User editor) {
        Article article = findArticleById(id);
        validateEditPermission(article, editor);
        
        boolean contentChanged = !article.getContent().equals(dto.getContent());
        
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setUpdatedAt(LocalDateTime.now());
        
        if (contentChanged) {
            createVersion(article, editor);
        }
        
        Article updated = articleRepository.save(article);
        searchService.indexArticle(updated);
        
        return updated;
    }
    
    private void createVersion(Article article, User creator) {
        ArticleVersion version = new ArticleVersion();
        version.setArticle(article);
        version.setContent(article.getContent());
        version.setVersionNumber(getNextVersionNumber(article));
        version.setCreatedBy(creator);
        version.setCreatedAt(LocalDateTime.now());
        
        versionRepository.save(version);
    }
}
```

### 2.2. Media Service
```java
@Service
public class MediaService {
    private final AmazonS3 s3Client;
    private final String bucketName;
    
    public String uploadMedia(MultipartFile file, String folder) {
        String key = generateKey(file, folder);
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());
            metadata.setContentLength(file.getSize());
            
            s3Client.putObject(bucketName, key, file.getInputStream(), metadata);
            
            return generateUrl(key);
        } catch (IOException e) {
            throw new MediaUploadException("Failed to upload file", e);
        }
    }
    
    public void deleteMedia(String url) {
        String key = extractKeyFromUrl(url);
        s3Client.deleteObject(bucketName, key);
    }
}
```

## 3. Controller Implementation

### 3.1. Article Controller
```java
@RestController
@RequestMapping("/api/v1/articles")
public class ArticleController {
    private final ArticleService articleService;
    private final MediaService mediaService;
    
    @PostMapping
    public ResponseEntity<ArticleResponse> createArticle(
        @RequestBody @Valid ArticleCreateDTO dto,
        @AuthenticationPrincipal User user
    ) {
        Article article = articleService.createArticle(dto, user);
        return ResponseEntity.ok(ArticleResponse.from(article));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ArticleResponse> updateArticle(
        @PathVariable UUID id,
        @RequestBody @Valid ArticleUpdateDTO dto,
        @AuthenticationPrincipal User user
    ) {
        Article article = articleService.updateArticle(id, dto, user);
        return ResponseEntity.ok(ArticleResponse.from(article));
    }
    
    @PostMapping("/{id}/media")
    public ResponseEntity<MediaResponse> uploadMedia(
        @PathVariable UUID id,
        @RequestParam("file") MultipartFile file,
        @AuthenticationPrincipal User user
    ) {
        String url = mediaService.uploadMedia(file, "articles/" + id);
        return ResponseEntity.ok(new MediaResponse(url));
    }
}
```

## 4. Search Implementation

### 4.1. Search Service
```java
@Service
public class SearchService {
    private final ElasticsearchClient esClient;
    private final ObjectMapper objectMapper;
    
    public void indexArticle(Article article) {
        IndexRequest<ArticleDocument> request = IndexRequest.of(i -> i
            .index("articles")
            .id(article.getId().toString())
            .document(ArticleDocument.from(article))
        );
        
        try {
            esClient.index(request);
        } catch (Exception e) {
            throw new SearchIndexingException("Failed to index article", e);
        }
    }
    
    public SearchResponse<ArticleDocument> searchArticles(
        String query,
        List<String> tags,
        Pageable pageable
    ) {
        // Implementation
    }
}
```

## 5. Version Control Implementation

### 5.1. Version Service
```java
@Service
public class VersionService {
    private final ArticleVersionRepository versionRepository;
    
    public List<ArticleVersion> getArticleHistory(UUID articleId) {
        return versionRepository.findByArticleIdOrderByVersionNumberDesc(articleId);
    }
    
    public Article revertToVersion(UUID articleId, Integer versionNumber, User editor) {
        // Implementation
    }
    
    public ArticleVersion compareVersions(UUID articleId, Integer v1, Integer v2) {
        // Implementation
    }
}
```
