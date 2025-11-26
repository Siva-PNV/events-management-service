package com.university.events.service.admin.dto;

public class AuthResult {
    private final String token;
    private final long expiresAt;
    private final Long id;
    private final String username;
    private final String role;

    public AuthResult(String token, long expiresAt, Long id, String username, String role) {
        this.token = token;
        this.expiresAt = expiresAt;
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public String getToken() { return token; }
    public long getExpiresAt() { return expiresAt; }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
}
