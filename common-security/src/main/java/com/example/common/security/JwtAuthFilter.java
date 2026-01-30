package com.example.common.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtVerifier jwtVerifier;

    public JwtAuthFilter(JwtVerifier jwtVerifier) {
        this.jwtVerifier = jwtVerifier;
    }

    /**
     * ระบุ path ที่ "ไม่ต้อง" ผ่าน JWT filter
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();

        return path.startsWith("/public")
                || path.startsWith("/actuator")

                // Swagger / OpenAPI
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.equals("/swagger-ui.html");
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getMethod() + " " + request.getRequestURI();
        String authHeader = request.getHeader("Authorization");

        // ไม่มี token → ปล่อยผ่าน (endpoint ที่ต้อง auth เดี๋ยว Security จัดการเอง)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("[JWT] No token -> {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            Claims claims = jwtVerifier.parseClaims(token);

            String email = claims.getSubject();
            String role = claims.get("role", String.class);

            role = role == null ? "" : role.trim().toUpperCase(Locale.ROOT);

            if (email == null || email.isBlank() || role.isBlank()) {
                log.warn("[JWT] Missing email/role -> email='{}' role='{}' -> {}", email, role, path);
                filterChain.doFilter(request, response);
                return;
            }

            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
            var authentication =
                    new UsernamePasswordAuthenticationToken(email, null, authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);

            log.info("[JWT] Authenticated -> email={} role={} -> {}", email, role, path);

        } catch (Exception ex) {
            log.warn("[JWT] INVALID token -> {} reason={}", path, ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}
