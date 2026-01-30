package com.example.user_service.user;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService svc;

    public UserController(UserService svc) {
        this.svc = svc;
    }

    // ===== list users =====
    @GetMapping
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(svc.list());
    }

    // ===== get user by id =====
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(svc.get(id));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "User not found"));
        }
    }

    // ===== create user =====
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody UserDtos.CreateUserRequest req) {
        try {
            return ResponseEntity.status(201).body(svc.create(req));
        } catch (RuntimeException ex) {
            if ("EMAIL_EXISTS".equals(ex.getMessage())) {
                return ResponseEntity.status(409)
                        .body(Map.of("message", "email already exists"));
            }
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "bad request"));
        }
    }

    // ===== update user =====
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody UserDtos.UpdateUserRequest req
    ) {
        try {
            return ResponseEntity.ok(svc.update(id, req));
        } catch (RuntimeException ex) {
            if ("NOT_FOUND".equals(ex.getMessage())) {
                return ResponseEntity.status(404)
                        .body(Map.of("message", "User not found"));
            }
            if ("EMAIL_EXISTS".equals(ex.getMessage())) {
                return ResponseEntity.status(409)
                        .body(Map.of("message", "email already exists"));
            }
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "bad request"));
        }
    }

    // ===== delete user =====
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            svc.delete(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "User not found"));
        }
    }
}
