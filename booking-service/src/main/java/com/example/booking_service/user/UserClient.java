package com.example.booking_service.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserClient {

    private final RestClient rest;

    public UserClient(
            @Value("${services.user.baseUrl}") String baseUrl,
            @Value("${internal.userServiceKey}") String key
    ) {
        this.rest = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("X-Internal-Key", key) // ต้องตรงกับ user-service
                .build();
    }

    public UserSummary getUserById(Long id) {
        return rest.get()
                .uri("/internal/users/{id}", id)
                .retrieve()
                .body(UserSummary.class);
    }

    public UserSummary getByEmail(String email) {
        return rest.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/internal/users/by-email")
                        .queryParam("email", email)
                        .build())
                .retrieve()
                .body(UserSummary.class);
    }

    public record UserSummary(
            Long id,
            String role,
            String name,
            String email,
            String phone
    ) {}
}
