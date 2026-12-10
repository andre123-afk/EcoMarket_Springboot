package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Pedido con sus líneas y, si existe, su pago")
public class OrderResponse {
    private final Long id;
    private final String customerName;
    private final String customerEmail;
    private final String customerPhone;
    private final String shippingAddress;
    private final String status;
    private final BigDecimal subtotal;
    private final BigDecimal shippingCost;
    private final BigDecimal total;
    private final LocalDateTime createdAt;
    private final List<OrderItemResponse> items;
    @Schema(description = "null mientras el pedido no se haya pagado")
    private final PaymentResponse payment;
    @Schema(description = "Estados a los que puede pasar ahora; lo decide el servidor")
    private final List<String> nextStatuses;

    public OrderResponse(Long id, String customerName, String customerEmail, String customerPhone,
                         String shippingAddress, String status, BigDecimal subtotal,
                         BigDecimal shippingCost, BigDecimal total, LocalDateTime createdAt,
                         List<OrderItemResponse> items, PaymentResponse payment,
                         List<String> nextStatuses) {
        this.id = id;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.shippingAddress = shippingAddress;
        this.status = status;
        this.subtotal = subtotal;
        this.shippingCost = shippingCost;
        this.total = total;
        this.createdAt = createdAt;
        this.items = items;
        this.payment = payment;
        this.nextStatuses = nextStatuses;
    }

    public Long getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public String getCustomerPhone() { return customerPhone; }
    public String getShippingAddress() { return shippingAddress; }
    public String getStatus() { return status; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getShippingCost() { return shippingCost; }
    public BigDecimal getTotal() { return total; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<OrderItemResponse> getItems() { return items; }
    public PaymentResponse getPayment() { return payment; }
    public List<String> getNextStatuses() { return nextStatuses; }
}
