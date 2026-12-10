package com.ecomarket.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

// Línea de un pedido: qué producto, cuántas unidades y a qué precio se vendió.
// Es la tabla intermedia que resuelve la relación N:M entre pedidos y productos.
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muchas líneas pertenecen a un pedido (N:1).
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id", nullable = false)
    private CustomerOrder order;

    // Muchas líneas apuntan al mismo producto (N:1).
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private int quantity;

    // Copia del precio al momento de comprar: no cambia si luego se edita el producto.
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    protected OrderItem() {
        // Constructor para JPA.
    }

    public OrderItem(CustomerOrder order, Product product, int quantity, BigDecimal unitPrice,
                     BigDecimal subtotal) {
        this.order = order;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    public Long getId() { return id; }
    public CustomerOrder getOrder() { return order; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getSubtotal() { return subtotal; }
}
