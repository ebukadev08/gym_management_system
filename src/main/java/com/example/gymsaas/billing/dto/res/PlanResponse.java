package com.example.gymsaas.billing.dto.res;

import java.math.BigDecimal;
import java.util.UUID;

public record PlanResponse(
        UUID id,
        String name,
        BigDecimal price,
        String currencyCode,
        Integer durationDays,
        boolean active
) {
}