package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Cliente registrado")
public class CustomerResponse {
    @Schema(example = "1") private final Long id;
    @Schema(example = "Ana Pérez") private final String name;
    @Schema(example = "ana@example.com") private final String email;
    @Schema(example = "+57 300 123 4567") private final String phone;
    @Schema(example = "Calle 10 # 5-20, Cúcuta") private final String address;
    private final LocalDateTime createdAt;
    @Schema(description = "Pedidos hechos con el correo del cliente", example = "3")
    private final long orderCount;

    public CustomerResponse(Long id, String name, String email, String phone, String address,
                            LocalDateTime createdAt, long orderCount) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.createdAt = createdAt;
        this.orderCount = orderCount;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public long getOrderCount() { return orderCount; }
}
