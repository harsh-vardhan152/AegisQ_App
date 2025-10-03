package com.aegisq.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {
    private JwtProperties jwt = new JwtProperties();

    @Data
    public static class JwtProperties {
        private String secret;
        private long expiration;
        private long refreshExpiration;
    }
}
