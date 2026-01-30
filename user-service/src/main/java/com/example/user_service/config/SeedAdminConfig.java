package com.example.user_service.config;

import com.example.user_service.user.Role;
import com.example.user_service.user.User;
import com.example.user_service.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SeedAdminConfig {

    @Bean
    public org.springframework.boot.CommandLineRunner seedAdmin(UserRepository repo, PasswordEncoder encoder) {
        return args -> {
            String email = "admin@test.com";

            if (!repo.existsByEmail(email)) {
                User u = User.builder()
                        .email(email)
                        .name("Admin")
                        .phone("0000000000")
                        .role(Role.admin)
                        .passwordHash(encoder.encode("admin1234"))
                        .build();
                repo.save(u);
                System.out.println("Seeded admin: admin@test.com / admin1234");
            }
        };
    }
}
