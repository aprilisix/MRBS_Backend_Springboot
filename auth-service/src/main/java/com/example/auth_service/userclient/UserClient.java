package com.example.auth_service.userclient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserClient {

    private final RestClient rest;
    private final String apiKey;

    public UserClient(
            @Value("${services.user.baseUrl}") String baseUrl,
            @Value("${internal.apiKey}") String apiKey
    ) {
        this.rest = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, "application/json")
                .build();
        this.apiKey = apiKey;
    }

    public InternalUser getByEmail(String email) {
        return rest.get()
                .uri(uri -> uri.path("/internal/users/by-email")
                        .queryParam("email", email)
                        .build())
                .header("X-Internal-Key", apiKey)
                .retrieve()
                .body(InternalUser.class);
    }

    public record InternalUser(
            Long id,
            String role,
            String name,
            String email,
            String phone,
            String passwordHash
    ) {}
}
