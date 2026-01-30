package com.example.user_service.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public UserService(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    private UserDtos.UserResponse toRes(User u) {
        UserDtos.UserResponse r = new UserDtos.UserResponse();
        r.setId(u.getId());
        r.setName(u.getName());
        r.setEmail(u.getEmail());
        r.setPhone(u.getPhone());
        r.setRole(u.getRole());
        r.setCreatedAt(u.getCreatedAt());
        return r;
    }

    // ===== list all users =====
    public List<UserDtos.UserResponse> list() {
        log.info("List users");
        return repo.findAll().stream().map(this::toRes).toList();
    }

    // ===== get user =====
    public UserDtos.UserResponse get(Long id) {
        User u = repo.findById(id).orElseThrow(() -> {
            log.warn("Get user failed: not found id={}", id);
            return new RuntimeException("NOT_FOUND");
        });
        return toRes(u);
    }

    // ===== create user =====
    public UserDtos.UserResponse create(UserDtos.CreateUserRequest req) {
        String email = req.getEmail().trim().toLowerCase();

        if (repo.existsByEmail(email)) {
            log.warn("Create user failed: email exists [{}]", email);
            throw new RuntimeException("EMAIL_EXISTS");
        }

        Role role = (req.getRole() == null) ? Role.user : req.getRole();

        User u = User.builder()
                .name(req.getName().trim())
                .email(email)
                .phone(req.getPhone())
                .role(role)
                .passwordHash(encoder.encode(req.getPassword()))
                .build();

        u = repo.save(u);

        log.info("User created: id={}, email={}, role={}",
                u.getId(), u.getEmail(), u.getRole());

        return toRes(u);
    }

    // ===== update user =====
    public UserDtos.UserResponse update(Long id, UserDtos.UpdateUserRequest req) {
        User u = repo.findById(id).orElseThrow(() -> {
            log.warn("Update user failed: not found id={}", id);
            return new RuntimeException("NOT_FOUND");
        });

        if (req.getEmail() != null) {
            String email = req.getEmail().trim().toLowerCase();
            if (!email.equals(u.getEmail()) && repo.existsByEmail(email)) {
                log.warn("Update user failed: email exists [{}]", email);
                throw new RuntimeException("EMAIL_EXISTS");
            }
            u.setEmail(email);
        }

        if (req.getName() != null) u.setName(req.getName().trim());
        if (req.getPhone() != null) u.setPhone(req.getPhone());
        if (req.getRole() != null) u.setRole(req.getRole());


        u = repo.save(u);

        log.info("User updated: id={}, email={}, role={}",
                u.getId(), u.getEmail(), u.getRole());

        return toRes(u);
    }

    // ===== delete user =====
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            log.warn("Delete user failed: not found id={}", id);
            throw new RuntimeException("NOT_FOUND");
        }

        repo.deleteById(id);
        log.info("User deleted: id={}", id);
    }
}
