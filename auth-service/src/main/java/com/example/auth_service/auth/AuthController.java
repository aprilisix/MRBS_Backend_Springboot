package com.example.auth_service.auth;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthDtos.LoginRequest req) {
        try {
            var res = authService.login(req);
            log.info("Login success: email={}, role={}",
                    req.getEmail(), res.getUser().getRole());
            return ResponseEntity.ok(res);
        } catch (RuntimeException ex) {
            log.warn("Login failed: email={}", req.getEmail());
            return ResponseEntity.status(401)
                    .body(Map.of("message", "invalid email or password"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        log.info("Logout called");
        return ResponseEntity.ok(Map.of("success", true));
    }
}
