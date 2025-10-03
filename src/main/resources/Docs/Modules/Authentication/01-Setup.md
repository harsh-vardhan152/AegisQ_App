        <artifactId>jjwt-api</artifactId>
        <version>0.11.5</version>
    </dependency>
    
    <!-- OAuth2 -->
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-oauth2-client</artifactId>
    </dependency>
</dependencies>
```

## 3. Configuration Steps

### 3.1. Database Setup
1. Create database schema
2. Configure application.properties:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/aegisq
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

### 3.2. Security Configuration
1. Create JWT configuration
2. Set up OAuth2 providers
3. Configure CORS and CSRF
4. Set up password encryption

### 3.3. Environment Variables
Required environment variables:
```
JWT_SECRET=your-256-bit-secret
JWT_EXPIRATION=86400000
OAUTH_GOOGLE_CLIENT_ID=your-client-id
OAUTH_GOOGLE_CLIENT_SECRET=your-client-secret
```

## 4. Implementation Checklist
- [ ] User entity and repository
- [ ] JWT service
- [ ] Authentication service
- [ ] User service
- [ ] Security config
- [ ] Controllers
- [ ] Exception handlers
- [ ] Unit tests
