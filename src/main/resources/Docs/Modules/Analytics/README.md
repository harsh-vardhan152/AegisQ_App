# Analytics Module

## Overview
The Analytics Module provides comprehensive tracking, analysis, and reporting of content performance, user engagement, and platform metrics across the AegisQ platform.

## Architecture
### Components
- MetricsCollector
- EventProcessor
- ReportGenerator
- DashboardService
- TrendAnalyzer
- RealTimeMonitor

### Database Schema
```sql
CREATE TABLE content_metrics (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    views INTEGER DEFAULT 0,
    unique_views INTEGER DEFAULT 0,
    avg_read_time INTERVAL,
    bounce_rate FLOAT,
    date DATE,
    created_at TIMESTAMP
);

CREATE TABLE user_interactions (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    user_id UUID REFERENCES users(id),
    interaction_type VARCHAR(50),
    duration INTEGER,
    metadata JSONB,
    created_at TIMESTAMP
);

CREATE TABLE social_metrics (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    platform VARCHAR(50),
    shares INTEGER DEFAULT 0,
    likes INTEGER DEFAULT 0,
    comments INTEGER DEFAULT 0,
    reach INTEGER DEFAULT 0,
    date DATE,
    created_at TIMESTAMP
);

CREATE TABLE conversion_events (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    event_type VARCHAR(50),
    value DECIMAL,
    metadata JSONB,
    created_at TIMESTAMP
);
```

## Metrics Collection
### Content Performance
- Pageviews
- Unique visitors
- Time on page
- Scroll depth
- Bounce rate
- Exit rate

### User Engagement
- Comments
- Shares
- Likes
- Bookmarks
- Follow-through rate

### Social Media Impact
- Platform-specific metrics
- Share counts
- Engagement rates
- Audience growth

## API Endpoints

### 1. Get Article Analytics
```http
GET /api/v1/analytics/articles/{articleId}
```
#### Query Parameters
- `startDate`: Start date for metrics
- `endDate`: End date for metrics
- `metrics`: Array of requested metrics
- `interval`: Data granularity (hourly/daily/weekly/monthly)

#### Response
```json
{
    "articleId": "550e8400-e29b-41d4-a716-446655440000",
    "timeRange": {
        "start": "2025-09-01T00:00:00Z",
        "end": "2025-09-30T23:59:59Z"
    },
    "overview": {
        "totalViews": 15000,
        "uniqueVisitors": 12000,
        "avgTimeOnPage": "00:04:30",
        "bounceRate": 0.25,
        "conversionRate": 0.08
    },
    "trends": {
        "daily": [
            {
                "date": "2025-09-30",
                "metrics": {
                    "views": 500,
                    "uniqueVisitors": 400,
                    "avgTimeOnPage": "00:04:15"
                }
            }
        ]
    },
    "social": {
        "total": {
            "shares": 250,
            "likes": 1200,
            "comments": 180
        },
        "byPlatform": {
            "twitter": {
                "shares": 120,
                "likes": 500,
                "comments": 80
            },
            "linkedin": {
                "shares": 130,
                "likes": 700,
                "comments": 100
            }
        }
    }
}
```

### 2. Real-time Analytics
```http
GET /api/v1/analytics/realtime
```
#### Response
```json
{
    "timestamp": "2025-09-30T16:00:00Z",
    "activeUsers": 250,
    "currentlyReading": [
        {
            "articleId": "550e8400-e29b-41d4-a716-446655440000",
            "title": "AI in Publishing",
            "activeReaders": 25,
            "avgEngagementTime": "00:03:45"
        }
    ],
    "recentEvents": [
        {
            "type": "VIEW",
            "articleId": "550e8400-e29b-41d4-a716-446655440000",
            "timestamp": "2025-09-30T15:59:55Z"
        }
    ]
}
```

### 3. Generate Custom Report
```http
POST /api/v1/analytics/reports
```
#### Request
```json
{
    "reportType": "CONTENT_PERFORMANCE",
    "timeRange": {
        "start": "2025-09-01T00:00:00Z",
        "end": "2025-09-30T23:59:59Z"
    },
    "metrics": [
        "VIEWS",
        "ENGAGEMENT",
        "CONVERSIONS"
    ],
    "filters": {
        "categories": ["Technology", "AI"],
        "authors": ["550e8400-e29b-41d4-a716-446655440000"]
    },
    "groupBy": "WEEKLY"
}
```
#### Response
```json
{
    "reportId": "cc0e8400-e29b-41d4-a716-446655440000",
    "status": "GENERATED",
    "data": {
        "summary": {
            "totalArticles": 25,
            "totalViews": 75000,
            "avgEngagement": "00:03:30"
        },
        "trends": [
            {
                "week": "2025-W39",
                "metrics": {
                    "views": 18750,
                    "engagement": "00:03:45",
                    "conversions": 150
                }
            }
        ]
    },
    "exportFormats": [
        {
            "type": "CSV",
            "url": "https://api.aegisq.com/reports/cc0e8400..."
        },
        {
            "type": "PDF",
            "url": "https://api.aegisq.com/reports/cc0e8400..."
        }
    ]
}
```

## Event Tracking
### Implementation
```javascript
// Client-side tracking snippet
window.AegisQ.track('articleView', {
    articleId: '550e8400-e29b-41d4-a716-446655440000',
    source: 'direct',
    metadata: {
        referrer: document.referrer,
        deviceType: 'desktop'
    }
});
```

### Server-side Processing
```java
@Service
public class EventProcessor {
    @Async
    public void processEvent(AnalyticsEvent event) {
        // Process and store analytics event
        // Update real-time metrics
        // Trigger alerts if necessary
    }
}
```

## Visualization Components
- Time series graphs
- Heat maps
- Funnel analysis
- Cohort analysis
- Geographic distribution

## Dependencies
```xml
<dependencies>
    <!-- Analytics Processing -->
    <dependency>
        <groupId>org.apache.spark</groupId>
        <artifactId>spark-core_2.12</artifactId>
        <version>3.3.0</version>
    </dependency>
    
    <!-- Time Series Analysis -->
    <dependency>
        <groupId>org.ta4j</groupId>
        <artifactId>ta4j-core</artifactId>
        <version>0.15</version>
    </dependency>
    
    <!-- Reporting -->
    <dependency>
        <groupId>net.sf.jasperreports</groupId>
        <artifactId>jasperreports</artifactId>
        <version>6.20.0</version>
    </dependency>
    
    <!-- Real-time Processing -->
    <dependency>
        <groupId>org.apache.kafka</groupId>
        <artifactId>kafka-streams</artifactId>
        <version>3.3.1</version>
    </dependency>
</dependencies>
```
