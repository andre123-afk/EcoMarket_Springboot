package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

// Una línea del carrito ya calculada por el servidor.
@Schema(description = "Línea del carrito con precio actual y aviso si no se puede comprar")
public class CartLineResponse {
    private final Long productId;
    private final String name;
    private final String imageUrl;
    private final BigDecimal unitPrice;
    private final int quantity;
    private final BigDecimal subtotal;
    private final int stock;
    private final boolean purchasable;
    @Schema(description = "Mensaje para el cliente si la línea tiene un problema; null si está bien")
    private final String warning;

    public CartLineResponse(Long productId, String name, String imageUrl, BigDecimal unitPrice,
                            int quantity, BigDecimal subtotal, int stock, boolean purchasable,
                            String warning) {
        this.productId = productId;
        this.name = name;
        this.imageUrl = imageUrl;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.stock = stock;
        this.purchasable = purchasable;
        this.warning = warning;
    }

    public Long getProductId() { return productId; }
    public String getName() { return name; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public BigDecimal getSubtotal() { return subtotal; }
    public int getStock() { return stock; }
    public boolean isPurchasable() { return purchasable; }
    public String getWarning() { return warning; }
}
