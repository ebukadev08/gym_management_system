package com.example.gymsaas.equipment.dto.req;

import jakarta.validation.constraints.NotBlank;

public record StatusRequest(

        @NotBlank(message = "Status is required")
        String status
) {
}