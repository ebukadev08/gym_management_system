package com.example.gymsaas.billing.dto.res;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        String reference,
        UUID subscriptionId,
        String planName,
        String memberName,
        BigDecimal amount,
        String currencyCode,
        String provider,
        String status,
        Instant paidAt,
        String checkoutUrl   // only filled when a payment is started
) {
}