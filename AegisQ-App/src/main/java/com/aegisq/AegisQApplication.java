package com.aegisq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.aegisq",
    "com.aegisq.security.config",
    "com.aegisq.security.service",
    "com.aegisq.security.controller"
})
@EntityScan("com.aegisq.security.entity")
@EnableJpaRepositories("com.aegisq.security.repository")
public class AegisQApplication {

    public static void main(String[] args) {
        SpringApplication.run(AegisQApplication.class, args);
    }
}
