package com.example.auth_service.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public class AuthDtos {

    @Data
    public static class LoginRequest {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data
    public static class AuthUserResponse {
        private Long id;
        private String role;
        private String name;
        private String email;
        private String phone;
    }

    @Data
    public static class LoginResponse {
        private String token;
        private AuthUserResponse user;
    }
}
