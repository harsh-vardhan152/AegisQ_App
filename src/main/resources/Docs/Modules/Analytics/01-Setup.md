# Analytics Module Setup Guide

## 1. Prerequisites
- Content and Publishing modules completed
- Elasticsearch for data storage
- Apache Kafka for event streaming
- Grafana/Kibana for visualization

## 2. Dependencies
```xml
<dependencies>
    <!-- Elasticsearch -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-elasticsearch</artifactId>
    </dependency>
    
    <!-- Apache Kafka -->
    <dependency>
        <groupId>org.springframework.kafka</groupId>
        <artifactId>spring-kafka</artifactId>
    </dependency>
    
    <!-- Metrics -->
    <dependency>
        <groupId>io.micrometer</groupId>
        <artifactId>micrometer-registry-prometheus</artifactId>
    </dependency>
    
    <!-- Data Processing -->
    <dependency>
        <groupId>org.apache.spark</groupId>
        <artifactId>spark-core_2.12</artifactId>
        <version>3.3.0</version>
    </dependency>
</dependencies>
```

## 3. Database Schema
```sql
-- Content Metrics
CREATE TABLE content_metrics (
    id UUID PRIMARY KEY,
    article_id UUID REFERENCES articles(id),
    metric_type VARCHAR(50),
    value NUMERIC,
    timestamp TIMESTAMP,
    metadata JSONB
);

-- User Engagement
CREATE TABLE user_engagement (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    article_id UUID REFERENCES articles(id),
    action_type VARCHAR(50),
    duration INTEGER,
    timestamp TIMESTAMP,
    metadata JSONB
);

-- Session Data
CREATE TABLE user_sessions (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    session_start TIMESTAMP,
    session_end TIMESTAMP,
    device_info JSONB,
    location_data JSONB
);

-- Conversion Events
CREATE TABLE conversion_events (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    article_id UUID REFERENCES articles(id),
    event_type VARCHAR(50),
    value NUMERIC,
    timestamp TIMESTAMP,
    metadata JSONB
);
```

## 4. Elasticsearch Mappings
```json
{
  "mappings": {
    "properties": {
      "articleId": {
        "type": "keyword"
      },
      "timestamp": {
        "type": "date"
      },
      "metrics": {
        "properties": {
          "views": { "type": "long" },
          "uniqueVisitors": { "type": "long" },
          "avgTimeOnPage": { "type": "float" },
          "bounceRate": { "type": "float" },
          "engagementScore": { "type": "float" }
        }
      },
      "location": {
        "type": "geo_point"
      }
    }
  }
}
```

## 5. Configuration Settings
```properties
# Elasticsearch
spring.elasticsearch.uris=http://localhost:9200
spring.elasticsearch.username=${ELASTIC_USER}
spring.elasticsearch.password=${ELASTIC_PASSWORD}

# Kafka Configuration
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=analytics-group
spring.kafka.consumer.auto-offset-reset=earliest

# Metrics
management.metrics.export.prometheus.enabled=true
management.endpoints.web.exposure.include=prometheus,health,info

# Analytics Processing
analytics.processing.batch-size=1000
analytics.processing.interval=5m
analytics.retention.period=365d
```

## 6. Implementation Checklist

### 6.1. Core Features
- [ ] Real-time analytics tracking
- [ ] Historical data analysis
- [ ] User behavior tracking
- [ ] Content performance metrics
- [ ] Custom event tracking

### 6.2. Reporting Features
- [ ] Automated reports
- [ ] Custom dashboards
- [ ] Export capabilities
- [ ] Alert system
- [ ] Trend analysis

### 6.3. Integration Points
- [ ] Content module
- [ ] User tracking
- [ ] Publishing metrics
- [ ] Social media analytics
- [ ] SEO metrics

## 7. Required Environment Variables
```bash
# Elasticsearch
ELASTIC_USER=your-elastic-user
ELASTIC_PASSWORD=your-elastic-password

# Kafka
KAFKA_BROKERS=localhost:9092
KAFKA_USERNAME=your-kafka-user
KAFKA_PASSWORD=your-kafka-password

# Monitoring
GRAFANA_API_KEY=your-grafana-key
PROMETHEUS_ENDPOINT=http://prometheus:9090
```

## 8. Initialization Steps
1. Set up database schema
2. Configure Elasticsearch indices
3. Set up Kafka topics
4. Initialize metrics collection
5. Configure dashboards
6. Set up automated reports
7. Configure alerts
8. Initialize data retention policies

## 9. Monitoring Setup
```yaml
# Prometheus config
scrape_configs:
  - job_name: 'aegisq-analytics'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080']

# Grafana dashboard config
dashboards:
  - name: 'Content Performance'
    uid: 'content-metrics'
    editable: true
    panels:
      - title: 'Page Views'
        type: 'graph'
      - title: 'Engagement'
        type: 'heatmap'
      - title: 'Conversions'
        type: 'stat'
```
