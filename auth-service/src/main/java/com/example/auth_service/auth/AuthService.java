package com.example.auth_service.auth;

import com.example.auth_service.userclient.UserClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserClient userClient;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserClient userClient, PasswordEncoder encoder, JwtService jwt) {
        this.userClient = userClient;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthDtos.LoginResponse login(AuthDtos.LoginRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        log.info("Login attempt: email={}", email);

        UserClient.InternalUser u;
        try {
            u = userClient.getByEmail(email);
        } catch (Exception ex) {
            log.warn("Login failed: user not found (or user-service error) [{}]", email);
            throw new RuntimeException("INVALID");
        }

        if (u == null || u.passwordHash() == null) {
            log.warn("Login failed: user not found [{}]", email);
            throw new RuntimeException("INVALID");
        }

        if (!encoder.matches(req.getPassword(), u.passwordHash())) {
            log.warn("Login failed: wrong password [{}]", email);
            throw new RuntimeException("INVALID");
        }

        String token = jwt.generateToken(
                u.email(),
                u.role().toUpperCase()
        );



        AuthDtos.AuthUserResponse user = new AuthDtos.AuthUserResponse();
        user.setId(u.id());
        user.setRole(u.role());
        user.setName(u.name());
        user.setEmail(u.email());
        user.setPhone(u.phone());

        AuthDtos.LoginResponse res = new AuthDtos.LoginResponse();
        res.setToken(token);
        res.setUser(user);

        log.info("Login success: userId={}, role={}", u.id(), u.role());
        return res;
    }
}
