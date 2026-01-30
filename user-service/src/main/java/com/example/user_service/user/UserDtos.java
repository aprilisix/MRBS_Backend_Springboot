package com.example.user_service.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.Instant;

public class UserDtos {

    @Data
    public static class UserResponse {
        private Long id;
        private String name;
        private String email;
        private String phone;
        private Role role;
        private Instant createdAt;
    }

    @Data
    public static class CreateUserRequest {
        @NotBlank private String name;
        @Email @NotBlank private String email;
        private String phone;
        private Role role;      // optional
        @NotBlank private String password;
    }

    @Data
    public static class UpdateUserRequest {
        // FE ส่งมาเป็น patch บางฟิลด์ได้ -> null = ไม่แก้
        private String name;
        private String email;
        private String phone;
        private Role role;
    }
}
