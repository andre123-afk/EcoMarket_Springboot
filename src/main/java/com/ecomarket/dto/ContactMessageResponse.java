package com.ecomarket.dto;

import java.time.LocalDateTime;

public class ContactMessageResponse {
    private final Long id;
    private final String name;
    private final String email;
    private final String message;
    private final LocalDateTime createdAt;

    public ContactMessageResponse(Long id, String name, String email, String message, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.message = message;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
