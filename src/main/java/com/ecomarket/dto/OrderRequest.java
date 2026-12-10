package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

// Datos para crear un pedido: comprador + productos. Los totales los calcula el servidor.
@Schema(description = "Pedido nuevo: datos del comprador y productos (sin precios)")
public class OrderRequest {
    @Schema(example = "Ana Pérez")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre admite hasta 120 caracteres")
    private String customerName;

    @Schema(example = "ana@example.com")
    @NotBlank(message = "El correo es obligatorio")
    @Size(max = 150, message = "El correo admite hasta 150 caracteres")
    private String customerEmail;

    @Schema(example = "+57 300 123 4567")
    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 30, message = "El teléfono admite hasta 30 caracteres")
    private String customerPhone;

    @Schema(example = "Calle 10 # 5-20, Cúcuta")
    @NotBlank(message = "La dirección de envío es obligatoria")
    @Size(max = 255, message = "La dirección admite hasta 255 caracteres")
    private String shippingAddress;

    @NotNull(message = "El pedido debe tener al menos un producto")
    @Size(min = 1, max = 50, message = "El pedido debe tener entre 1 y 50 productos distintos")
    @Valid
    private List<OrderItemRequest> items = new ArrayList<>();

    public OrderRequest() {
    }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public List<OrderItemRequest> getItems() { return items; }
    public void setItems(List<OrderItemRequest> items) { this.items = items; }
}
