package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

// Resumen del carrito calculado en el servidor: el navegador solo lo muestra.
@Schema(description = "Cotización del carrito: líneas, subtotal, envío y total")
public class CartQuoteResponse {
    private final List<CartLineResponse> lines;
    private final BigDecimal subtotal;
    private final BigDecimal shippingCost;
    private final BigDecimal total;
    @Schema(description = "Desde este subtotal el envío es gratis", example = "50.00")
    private final BigDecimal freeShippingFrom;
    @Schema(description = "true si todas las líneas se pueden comprar y el carrito no está vacío")
    private final boolean canCheckout;

    public CartQuoteResponse(List<CartLineResponse> lines, BigDecimal subtotal, BigDecimal shippingCost,
                             BigDecimal total, BigDecimal freeShippingFrom, boolean canCheckout) {
        this.lines = lines;
        this.subtotal = subtotal;
        this.shippingCost = shippingCost;
        this.total = total;
        this.freeShippingFrom = freeShippingFrom;
        this.canCheckout = canCheckout;
    }

    public List<CartLineResponse> getLines() { return lines; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getShippingCost() { return shippingCost; }
    public BigDecimal getTotal() { return total; }
    public BigDecimal getFreeShippingFrom() { return freeShippingFrom; }
    public boolean isCanCheckout() { return canCheckout; }
}
