# Content Management Module

## Overview
The Content Management module handles all aspects of content creation, storage, versioning, and management within the AegisQ platform.

## Architecture
### Components
- ContentService
- VersioningService
- MediaService
- TaggingService
- CategoryService
- DraftManager

### Database Schema
```sql
CREATE TABLE articles (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT,
    author_id UUID REFERENCES users(id),
    status VARCHAR(50),
    published_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    meta_data JSONB
);

CREATE TABLE article_versions (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    content TEXT,
    version_number INTEGER,
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMP,
    change_summary TEXT
);

CREATE TABLE media (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    type VARCHAR(50),
    url VARCHAR(255),
    filename VARCHAR(255),
    size_bytes BIGINT,
    mime_type VARCHAR(100),
    created_at TIMESTAMP
);

CREATE TABLE tags (
    id UUID PRIMARY KEY,
    name VARCHAR(100) UNIQUE
);

CREATE TABLE article_tags (
    article_id UUID REFERENCES articles(id),
    tag_id UUID REFERENCES tags(id),
    PRIMARY KEY (article_id, tag_id)
);
```

## API Endpoints

### 1. Create Article
```http
POST /api/v1/articles
```
#### Request
```json
{
    "title": "AI in Modern Publishing",
    "content": "# Introduction\nAI is revolutionizing...",
    "tags": ["AI", "Publishing", "Technology"],
    "metadata": {
        "coverImage": "https://...",
        "summary": "An overview of AI in publishing",
        "readingTime": 5
    }
}
```
#### Response
```json
{
    "articleId": "550e8400-e29b-41d4-a716-446655440000",
    "title": "AI in Modern Publishing",
    "status": "DRAFT",
    "authorId": "123e4567-e89b-12d3-a456-426614174000",
    "createdAt": "2025-09-30T12:00:00Z",
    "metadata": {
        "coverImage": "https://...",
        "summary": "An overview of AI in publishing",
        "readingTime": 5
    },
    "tags": ["AI", "Publishing", "Technology"]
}
```

### 2. Update Article
```http
PUT /api/v1/articles/{articleId}
```
#### Request
```json
{
    "title": "AI in Modern Publishing: 2025 Edition",
    "content": "# Introduction\nAI is revolutionizing...",
    "tags": ["AI", "Publishing", "Technology", "2025"],
    "metadata": {
        "coverImage": "https://...",
        "summary": "Updated overview of AI in publishing",
        "readingTime": 6
    }
}
```
#### Response
```json
{
    "articleId": "550e8400-e29b-41d4-a716-446655440000",
    "version": 2,
    "title": "AI in Modern Publishing: 2025 Edition",
    "status": "DRAFT",
    "lastModified": "2025-09-30T12:30:00Z",
    "metadata": {
        "coverImage": "https://...",
        "summary": "Updated overview of AI in publishing",
        "readingTime": 6
    },
    "tags": ["AI", "Publishing", "Technology", "2025"]
}
```

### 3. Upload Media
```http
POST /api/v1/articles/{articleId}/media
```
#### Request
```http
Content-Type: multipart/form-data

file: [binary]
metadata: {
    "alt": "AI Publishing Diagram",
    "caption": "Overview of AI Publishing Process"
}
```
#### Response
```json
{
    "mediaId": "770e8400-e29b-41d4-a716-446655440000",
    "url": "https://storage.aegisq.com/media/770e8400...",
    "filename": "ai-publishing-diagram.png",
    "mimeType": "image/png",
    "size": 1024567,
    "metadata": {
        "alt": "AI Publishing Diagram",
        "caption": "Overview of AI Publishing Process"
    }
}
```

### 4. Get Article History
```http
GET /api/v1/articles/{articleId}/history
```
#### Response
```json
{
    "articleId": "550e8400-e29b-41d4-a716-446655440000",
    "versions": [
        {
            "versionId": 2,
            "changedBy": "John Doe",
            "timestamp": "2025-09-30T12:30:00Z",
            "changeSummary": "Updated title and content"
        },
        {
            "versionId": 1,
            "changedBy": "John Doe",
            "timestamp": "2025-09-30T12:00:00Z",
            "changeSummary": "Initial creation"
        }
    ]
}
```

### 5. Search Articles
```http
GET /api/v1/articles/search
```
#### Query Parameters
- `q`: Search query
- `tags`: Comma-separated tags
- `status`: Article status
- `page`: Page number
- `size`: Page size

#### Response
```json
{
    "total": 150,
    "page": 1,
    "size": 10,
    "articles": [
        {
            "articleId": "550e8400-e29b-41d4-a716-446655440000",
            "title": "AI in Modern Publishing: 2025 Edition",
            "summary": "Updated overview of AI in publishing",
            "author": "John Doe",
            "status": "PUBLISHED",
            "publishedAt": "2025-09-30T13:00:00Z"
        }
        // ... more articles
    ]
}
```

## Content Versioning
- Each change creates a new version
- Complete history maintained
- Ability to revert to previous versions
- Diff view between versions
- Automatic conflict resolution

## Media Management
- Supported formats: Images, Videos, PDFs, etc.
- Automatic image optimization
- CDN integration
- Metadata extraction
- Thumbnail generation

## Search & Indexing
- Full-text search
- Tag-based filtering
- Category navigation
- Author filtering
- Status-based filtering

## Dependencies
```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-elasticsearch</artifactId>
    </dependency>
    <dependency>
        <groupId>com.amazonaws</groupId>
        <artifactId>aws-java-sdk-s3</artifactId>
        <version>1.12.261</version>
    </dependency>
</dependencies>
```
