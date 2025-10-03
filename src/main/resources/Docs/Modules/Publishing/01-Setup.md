# Publishing Module Setup Guide

## 1. Prerequisites
- Content module completed
- Workflow module completed
- AWS S3 or similar storage service
- Redis for caching
- Message queue (RabbitMQ/Kafka)

## 2. Dependencies
```xml
<dependencies>
    <!-- AWS SDK -->
    <dependency>
        <groupId>com.amazonaws</groupId>
        <artifactId>aws-java-sdk-s3</artifactId>
        <version>1.12.261</version>
    </dependency>
    
    <!-- Social Media APIs -->
    <dependency>
        <groupId>org.twitter4j</groupId>
        <artifactId>twitter4j-core</artifactId>
        <version>4.0.7</version>
    </dependency>
    <dependency>
        <groupId>com.linkedin</groupId>
        <artifactId>linkedin-api-client</artifactId>
        <version>2.0.0</version>
    </dependency>
    
    <!-- PDF Generation -->
    <dependency>
        <groupId>com.itextpdf</groupId>
        <artifactId>itext7-core</artifactId>
        <version>7.2.3</version>
    </dependency>
    
    <!-- Message Queue -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-amqp</artifactId>
    </dependency>
</dependencies>
```

## 3. Database Schema
```sql
-- Publishing Configuration
CREATE TABLE publishing_configs (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    platform VARCHAR(50),
    config JSONB,
    created_at TIMESTAMP
);

-- Publication Schedule
CREATE TABLE publication_schedule (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    platform VARCHAR(50),
    scheduled_time TIMESTAMP,
    status VARCHAR(50),
    created_at TIMESTAMP
);

-- Published Content
CREATE TABLE published_content (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    platform VARCHAR(50),
    url VARCHAR(255),
    published_at TIMESTAMP,
    metadata JSONB
);

-- Distribution Channels
CREATE TABLE distribution_channels (
    id UUID PRIMARY KEY,
    name VARCHAR(100),
    type VARCHAR(50),
    config JSONB,
    active BOOLEAN,
    created_at TIMESTAMP
);
```

## 4. Configuration Settings
```properties
# AWS Configuration
aws.s3.bucket=aegisq-published
aws.s3.region=us-east-1

# Social Media APIs
twitter.api.key=${TWITTER_API_KEY}
twitter.api.secret=${TWITTER_API_SECRET}
linkedin.client.id=${LINKEDIN_CLIENT_ID}
linkedin.client.secret=${LINKEDIN_CLIENT_SECRET}

# Message Queue
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=${RABBITMQ_USER}
spring.rabbitmq.password=${RABBITMQ_PASSWORD}

# Redis Cache
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.password=${REDIS_PASSWORD}
```

## 5. Implementation Checklist

### 5.1. Core Features
- [ ] Multi-platform publishing
- [ ] Scheduling system
- [ ] Format conversion
- [ ] Distribution tracking
- [ ] Analytics integration

### 5.2. Publishing Platforms
- [ ] Web platform
- [ ] Mobile apps
- [ ] Social media
- [ ] Email newsletters
- [ ] RSS feeds
- [ ] PDF generation

### 5.3. Supporting Features
- [ ] Content optimization
- [ ] Media processing
- [ ] SEO management
- [ ] Schedule management
- [ ] Analytics tracking

## 6. Required Environment Variables
```bash
# AWS Credentials
AWS_ACCESS_KEY_ID=your-access-key
AWS_SECRET_ACCESS_KEY=your-secret-key
AWS_REGION=us-east-1

# Social Media APIs
TWITTER_API_KEY=your-twitter-key
TWITTER_API_SECRET=your-twitter-secret
LINKEDIN_CLIENT_ID=your-linkedin-id
LINKEDIN_CLIENT_SECRET=your-linkedin-secret

# Message Queue
RABBITMQ_USER=your-rabbitmq-user
RABBITMQ_PASSWORD=your-rabbitmq-password

# Redis
REDIS_PASSWORD=your-redis-password
```

## 7. Initialization Steps
1. Set up database schema
2. Configure distribution channels
3. Set up message queues
4. Initialize caching system
5. Configure external APIs
6. Set up monitoring
7. Initialize analytics tracking
