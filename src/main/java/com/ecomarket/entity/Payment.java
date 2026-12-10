package com.ecomarket.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Pago simulado de un pedido. Un pedido tiene como máximo un pago:
// OrderService lo comprueba antes de guardar (409 si ya está pagado).
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id", nullable = false)
    private CustomerOrder order;

    @Column(nullable = false, length = 20)
    private String method;

    @Column(nullable = false, length = 20)
    private String status;

    // El monto lo fija el servidor (total del pedido); el cliente no lo envía.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    // Código que verá el cliente como comprobante, por ejemplo PAY-3F9A1C2B.
    @Column(nullable = false, length = 40)
    private String reference;

    @Column(name = "paid_at", nullable = false)
    private LocalDateTime paidAt;

    protected Payment() {
        // Constructor para JPA.
    }

    public Payment(CustomerOrder order, String method, BigDecimal amount, String reference) {
        this.order = order;
        this.method = method;
        this.amount = amount;
        this.reference = reference;
        this.status = "APROBADO";
        this.paidAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public CustomerOrder getOrder() { return order; }
    public String getMethod() { return method; }
    public String getStatus() { return status; }
    public BigDecimal getAmount() { return amount; }
    public String getReference() { return reference; }
    public LocalDateTime getPaidAt() { return paidAt; }

    public void setStatus(String status) { this.status = status; }
}
