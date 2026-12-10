package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

// Una línea del carrito: solo ID y cantidad. El precio NUNCA viene del navegador:
// el servidor lo lee de la base de datos.
@Schema(description = "Producto y cantidad que se quiere comprar")
public class OrderItemRequest {
    @Schema(example = "1")
    @NotNull(message = "El producto es obligatorio")
    @Positive(message = "El ID de producto debe ser positivo")
    private Long productId;

    @Schema(example = "2")
    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad mínima es 1")
    @Digits(integer = 2, fraction = 0, message = "La cantidad máxima por producto es 99")
    private Integer quantity;

    public OrderItemRequest() {
    }

    public OrderItemRequest(Long productId, Integer quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
