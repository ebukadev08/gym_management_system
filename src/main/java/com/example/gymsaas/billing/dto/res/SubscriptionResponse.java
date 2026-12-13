package com.example.gymsaas.billing.dto.res;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record SubscriptionResponse(
        UUID id,
        UUID memberId,
        String memberName,
        UUID planId,
        String planName,
        BigDecimal price,
        String currencyCode,
        String status,
        LocalDate startsOn,
        LocalDate endsOn
) {
}