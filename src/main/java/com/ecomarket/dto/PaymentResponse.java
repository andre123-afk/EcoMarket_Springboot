package com.ecomarket.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse {
    private final String method;
    private final String status;
    private final BigDecimal amount;
    private final String reference;
    private final LocalDateTime paidAt;

    public PaymentResponse(String method, String status, BigDecimal amount,
                           String reference, LocalDateTime paidAt) {
        this.method = method;
        this.status = status;
        this.amount = amount;
        this.reference = reference;
        this.paidAt = paidAt;
    }

    public String getMethod() { return method; }
    public String getStatus() { return status; }
    public BigDecimal getAmount() { return amount; }
    public String getReference() { return reference; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
