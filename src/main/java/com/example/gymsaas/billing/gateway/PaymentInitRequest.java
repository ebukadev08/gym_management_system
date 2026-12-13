package com.example.gymsaas.billing.gateway;

import java.math.BigDecimal;

public record PaymentInitRequest(
        String reference,
        BigDecimal amount,
        String currencyCode,
        String customerEmail,
        boolean simulateFailure   // only the demo gateway uses this
) {
}