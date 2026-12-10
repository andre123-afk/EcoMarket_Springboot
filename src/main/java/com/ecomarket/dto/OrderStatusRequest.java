package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Nuevo estado del pedido (ENVIADO, ENTREGADO o CANCELADO)")
public class OrderStatusRequest {
    @Schema(description = "ENVIADO, ENTREGADO o CANCELADO", example = "ENVIADO")
    @NotBlank(message = "El estado es obligatorio")
    private String status;

    public OrderStatusRequest() {
    }

    public OrderStatusRequest(String status) {
        this.status = status;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
