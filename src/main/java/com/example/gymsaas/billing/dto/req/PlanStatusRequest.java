package com.example.gymsaas.billing.dto.req;

import jakarta.validation.constraints.NotNull;

public record PlanStatusRequest(

        @NotNull(message = "Active flag is required")
        Boolean active
) {
}