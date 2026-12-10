package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

// Contenido del carrito para cotizar. @Valid en la lista valida también cada línea.
@Schema(description = "Productos del carrito para calcular precios y totales")
public class CartRequest {
    @NotNull(message = "La lista de productos es obligatoria")
    @Size(max = 50, message = "El carrito admite hasta 50 productos distintos")
    @Valid
    private List<OrderItemRequest> items = new ArrayList<>();

    public CartRequest() {
    }

    public List<OrderItemRequest> getItems() { return items; }
    public void setItems(List<OrderItemRequest> items) { this.items = items; }
}
