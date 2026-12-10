package com.ecomarket.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Un pedido de la tienda. Se llama CustomerOrder porque ORDER es palabra reservada en SQL;
// la tabla se llama orders. Sin List<OrderItem>: las líneas se consultan desde OrderItem (N:1),
// igual que en el curso Product → Category.
@Entity
@Table(name = "orders")
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Datos del comprador (todavía no hay usuarios: la autenticación llega en la sesión 08).
    @Column(name = "customer_name", nullable = false, length = 120)
    private String customerName;

    @Column(name = "customer_email", nullable = false, length = 150)
    private String customerEmail;

    @Column(name = "customer_phone", nullable = false, length = 30)
    private String customerPhone;

    @Column(name = "shipping_address", nullable = false, length = 255)
    private String shippingAddress;

    // Texto: PENDIENTE, PAGADO, ENVIADO, ENTREGADO o CANCELADO (los valida OrderService).
    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "shipping_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal shippingCost;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected CustomerOrder() {
        // Constructor para JPA.
    }

    public CustomerOrder(String customerName, String customerEmail, String customerPhone,
                         String shippingAddress, BigDecimal subtotal, BigDecimal shippingCost,
                         BigDecimal total) {
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.shippingAddress = shippingAddress;
        this.subtotal = subtotal;
        this.shippingCost = shippingCost;
        this.total = total;
        this.status = "PENDIENTE"; // Todo pedido nace pendiente de pago.
        this.createdAt = LocalDateTime.now();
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

    // Solo el estado cambia después de crear el pedido; los importes quedan fijos.
    public void setStatus(String status) { this.status = status; }
}
