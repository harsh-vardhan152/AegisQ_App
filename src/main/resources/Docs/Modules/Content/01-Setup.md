# Content Module Setup

## 1. Prerequisites
- Authentication module completed
- PostgreSQL database
- AWS S3 or similar storage service for media
- Elasticsearch for content search

## 2. Dependencies
Add to pom.xml:
```xml
<dependencies>
    <!-- JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- Elasticsearch -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-elasticsearch</artifactId>
    </dependency>
    
    <!-- AWS S3 -->
    <dependency>
        <groupId>com.amazonaws</groupId>
        <artifactId>aws-java-sdk-s3</artifactId>
        <version>1.12.261</version>
    </dependency>
    
    <!-- Markdown Processing -->
    <dependency>
        <groupId>com.vladsch.flexmark</groupId>
        <artifactId>flexmark-all</artifactId>
        <version>0.64.0</version>
    </dependency>
</dependencies>
```

## 3. Configuration Steps

### 3.1. Database Setup
```sql
-- Core content tables
CREATE TABLE articles (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,
    content TEXT,
    status VARCHAR(50),
    author_id UUID REFERENCES users(id),
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    published_at TIMESTAMP,
    metadata JSONB
);

CREATE TABLE article_versions (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    content TEXT,
    version_number INTEGER,
    created_by UUID REFERENCES users(id),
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

### 3.2. Environment Configuration
```properties
# application.properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# AWS S3 Configuration
aws.s3.bucket=aegisq-content
aws.s3.region=us-east-1

# Elasticsearch Configuration
spring.elasticsearch.uris=http://localhost:9200
spring.elasticsearch.username=elastic
spring.elasticsearch.password=${ELASTIC_PASSWORD}
```

## 4. Implementation Checklist

### 4.1. Core Components
- [ ] Article entity and repository
- [ ] Version control system
- [ ] Media management service
- [ ] Search indexing service
- [ ] Content validation service

### 4.2. Supporting Features
- [ ] Tagging system
- [ ] Version history
- [ ] Content templates
- [ ] Draft management
- [ ] Media library

### 4.3. Integration Points
- [ ] Authentication integration
- [ ] Workflow triggers
- [ ] Search indexing
- [ ] Analytics hooks

## 5. Required Environment Variables
```bash
ELASTIC_PASSWORD=your-elastic-password
AWS_ACCESS_KEY_ID=your-aws-key
AWS_SECRET_ACCESS_KEY=your-aws-secret
AWS_REGION=us-east-1
```

## 6. Initialization Steps
1. Create database schema
2. Configure Elasticsearch indices
3. Set up S3 bucket and permissions
4. Initialize content templates
5. Set up version control
6. Configure search indexing
