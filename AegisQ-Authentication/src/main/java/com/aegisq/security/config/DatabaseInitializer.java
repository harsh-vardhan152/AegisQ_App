package com.aegisq.security.config;

import com.aegisq.security.entity.User;
import com.aegisq.security.entity.UserRole;
import com.aegisq.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@RequiredArgsConstructor
public class DatabaseInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Check if any SUPER_ADMIN exists
        if (userRepository.countByRolesContaining(UserRole.SUPER_ADMIN) == 0) {
            User superAdmin = User.builder()
                    .email("superadmin@aegisq.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .firstName("Super")
                    .lastName("Admin")
                    .roles(Collections.singleton(UserRole.SUPER_ADMIN))
                    .enabled(true)
                    .accountNonLocked(true)
                    .accountNonExpired(true)
                    .credentialsNonExpired(true)
                    .build();

            userRepository.save(superAdmin);
            System.out.println("================================================================");
            System.out.println("Default SUPER_ADMIN user created successfully!");
            System.out.println("Email: superadmin@aegisq.com");
            System.out.println("Password: Admin@123");
            System.out.println("Please change the password after first login.");
            System.out.println("================================================================");
        }
    }
}
