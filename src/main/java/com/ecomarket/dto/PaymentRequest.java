package com.ecomarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

// Solo se elige el método. El monto lo pone el servidor y NO se piden datos de tarjeta:
// el cobro es simulado.
@Schema(description = "Método de pago elegido (pago simulado)")
public class PaymentRequest {
    @Schema(description = "TARJETA, PSE, NEQUI o CONTRA_ENTREGA", example = "NEQUI")
    @NotBlank(message = "El método de pago es obligatorio")
    private String method;

    public PaymentRequest() {
    }

    public PaymentRequest(String method) {
        this.method = method;
    }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
}
