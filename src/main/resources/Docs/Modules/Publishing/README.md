# Publishing Module

## Overview
The Publishing Module manages the final stage of content distribution, handling multi-channel publishing, format conversion, and content distribution across various platforms.

## Architecture
### Components
- PublishingOrchestrator
- FormatConverter
- ChannelManager
- DistributionService
- SchedulingService
- MetadataEnricher

### Database Schema
```sql
CREATE TABLE publications (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    status VARCHAR(50),
    publish_date TIMESTAMP,
    channels JSONB,
    metadata JSONB,
    created_at TIMESTAMP
);

CREATE TABLE distribution_channels (
    id UUID PRIMARY KEY,
    name VARCHAR(100),
    type VARCHAR(50),
    config JSONB,
    active BOOLEAN,
    created_at TIMESTAMP
);

CREATE TABLE publication_logs (
    id UUID PRIMARY KEY,
    publication_id UUID REFERENCES publications(id),
    channel_id UUID REFERENCES distribution_channels(id),
    status VARCHAR(50),
    response JSONB,
    created_at TIMESTAMP
);

CREATE TABLE scheduled_publications (
    id UUID PRIMARY KEY,
    publication_id UUID REFERENCES publications(id),
    scheduled_time TIMESTAMP,
    status VARCHAR(50),
    retry_count INTEGER DEFAULT 0,
    last_attempt TIMESTAMP
);
```

## Publishing Channels
1. Web Platform
2. Mobile Apps
3. Social Media
   - Twitter/X
   - LinkedIn
   - Facebook
4. Email Newsletter
5. RSS Feeds
6. PDF Generation
7. Third-party Integrations

## API Endpoints

### 1. Publish Content
```http
POST /api/v1/publishing/publish
```
#### Request
```json
{
    "articleId": "550e8400-e29b-41d4-a716-446655440000",
    "channels": [
        {
            "type": "WEB",
            "options": {
                "featured": true,
                "categorySlug": "technology"
            }
        },
        {
            "type": "SOCIAL_MEDIA",
            "platforms": ["TWITTER", "LINKEDIN"],
            "options": {
                "scheduling": {
                    "twitter": "2025-09-30T16:00:00Z",
                    "linkedin": "2025-09-30T17:00:00Z"
                }
            }
        },
        {
            "type": "PDF",
            "options": {
                "template": "professional",
                "includeCover": true
            }
        }
    ],
    "metadata": {
        "seoTitle": "Optimized Title for SEO",
        "socialDescription": "Engaging social media description"
    }
}
```
#### Response
```json
{
    "publicationId": "aa0e8400-e29b-41d4-a716-446655440000",
    "status": "IN_PROGRESS",
    "channels": {
        "web": {
            "status": "PUBLISHED",
            "url": "https://aegisq.com/articles/ai-in-publishing"
        },
        "social_media": {
            "twitter": {
                "status": "SCHEDULED",
                "scheduledTime": "2025-09-30T16:00:00Z"
            },
            "linkedin": {
                "status": "SCHEDULED",
                "scheduledTime": "2025-09-30T17:00:00Z"
            }
        },
        "pdf": {
            "status": "PROCESSING"
        }
    }
}
```

### 2. Get Publication Status
```http
GET /api/v1/publishing/publications/{publicationId}/status
```
#### Response
```json
{
    "publicationId": "aa0e8400-e29b-41d4-a716-446655440000",
    "articleId": "550e8400-e29b-41d4-a716-446655440000",
    "overallStatus": "PARTIALLY_COMPLETE",
    "channels": {
        "web": {
            "status": "PUBLISHED",
            "timestamp": "2025-09-30T15:30:00Z",
            "url": "https://aegisq.com/articles/ai-in-publishing",
            "analytics": {
                "views": 150,
                "shares": 25
            }
        },
        "social_media": {
            "twitter": {
                "status": "SCHEDULED",
                "scheduledTime": "2025-09-30T16:00:00Z"
            },
            "linkedin": {
                "status": "SCHEDULED",
                "scheduledTime": "2025-09-30T17:00:00Z"
            }
        },
        "pdf": {
            "status": "COMPLETED",
            "url": "https://aegisq.com/pdfs/aa0e8400..."
        }
    }
}
```

### 3. Channel Management
```http
POST /api/v1/publishing/channels
```
#### Request
```json
{
    "name": "Medium Integration",
    "type": "THIRD_PARTY",
    "config": {
        "apiKey": "****",
        "publicationId": "medium-pub-id",
        "defaultStatus": "draft"
    },
    "metadata": {
        "category": "Blog Platforms",
        "priority": 2
    }
}
```
#### Response
```json
{
    "channelId": "bb0e8400-e29b-41d4-a716-446655440000",
    "name": "Medium Integration",
    "type": "THIRD_PARTY",
    "status": "CONFIGURED",
    "createdAt": "2025-09-30T15:45:00Z"
}
```

## Format Converters
### Supported Conversions
1. Markdown to HTML
2. HTML to PDF
3. Content to Social Media Posts
4. Rich Text to Plain Text
5. HTML to AMP

### Example Converter Configuration
```java
@Configuration
public class ConverterConfig {
    @Bean
    public FormatConverter markdownToHtmlConverter() {
        return new MarkdownConverter(Options.builder()
            .enableTables(true)
            .enableCodeHighlighting(true)
            .build());
    }

    @Bean
    public FormatConverter htmlToPdfConverter() {
        return new PdfConverter(PdfOptions.builder()
            .pageSize(PageSize.A4)
            .enableHeaderFooter(true)
            .build());
    }
}
```

## Distribution Strategies
### Web Publishing
- SEO Optimization
- Responsive Layout
- Cache Management
- CDN Distribution

### Social Media
- Platform-specific Formatting
- Media Optimization
- Hashtag Management
- Engagement Tracking

### PDF Generation
- Template System
- Dynamic Styling
- Table of Contents
- Watermarking

## Dependencies
```xml
<dependencies>
    <!-- PDF Generation -->
    <dependency>
        <groupId>com.itextpdf</groupId>
        <artifactId>itext7-core</artifactId>
        <version>7.2.3</version>
    </dependency>
    
    <!-- Markdown Processing -->
    <dependency>
        <groupId>com.vladsch.flexmark</groupId>
        <artifactId>flexmark-all</artifactId>
        <version>0.64.0</version>
    </dependency>
    
    <!-- Social Media Integration -->
    <dependency>
        <groupId>org.twitter4j</groupId>
        <artifactId>twitter4j-core</artifactId>
        <version>4.0.7</version>
    </dependency>
    
    <!-- CDN Integration -->
    <dependency>
        <groupId>com.amazonaws</groupId>
        <artifactId>aws-java-sdk-cloudfront</artifactId>
        <version>1.12.261</version>
    </dependency>
</dependencies>
```
