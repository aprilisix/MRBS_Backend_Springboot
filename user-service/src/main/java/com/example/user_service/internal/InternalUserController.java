package com.example.user_service.internal;

import com.example.user_service.user.User;
import com.example.user_service.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/internal/users")
public class InternalUserController {

    private final UserRepository userRepo;
    private final String apiKey;

    public InternalUserController(
            UserRepository userRepo,
            @Value("${internal.apiKey}") String apiKey
    ) {
        this.userRepo = userRepo;
        this.apiKey = apiKey;
    }

    @GetMapping("/by-email")
    public ResponseEntity<?> getByEmail(
            @RequestHeader(value = "X-Internal-Key", required = false) String key,
            @RequestParam String email
    ) {
        if (key == null || !key.equals(apiKey)) {
            return ResponseEntity.status(401).body(Map.of("message", "unauthorized"));
        }

        String normalized = email.trim().toLowerCase();

        User u = userRepo.findByEmail(normalized)
                .orElseThrow(() -> new RuntimeException("NOT_FOUND"));

        return ResponseEntity.ok(new InternalUserResponse(
                u.getId(),
                u.getRole().name(),
                u.getName(),
                u.getEmail(),
                u.getPhone(),
                u.getPasswordHash()
        ));
    }

    public record InternalUserResponse(
            Long id,
            String role,
            String name,
            String email,
            String phone,
            String passwordHash
    ) {}

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @RequestHeader(value = "X-Internal-Key", required = false) String key,
            @PathVariable Long id
    ) {
        if (key == null || !key.equals(apiKey)) {
            return ResponseEntity.status(401).body(Map.of("message", "unauthorized"));
        }

        User u = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("NOT_FOUND"));

        // ไม่จำเป็นต้องส่ง passwordHash ให้ booking
        return ResponseEntity.ok(new InternalUserPublicResponse(
                u.getId(),
                u.getRole().name(),
                u.getName(),
                u.getEmail(),
                u.getPhone()
        ));
    }

    public record InternalUserPublicResponse(
            Long id,
            String role,
            String name,
            String email,
            String phone
    ) {}

}
