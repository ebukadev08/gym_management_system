package com.example.gymsaas.gymClasses.dto.req;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GymClassRequest(

        @NotBlank(message = "Class name is required")
        @Size(max = 150, message = "Class name is too long")
        String name,

        String description,

        @NotNull(message = "Capacity is required")
        @Min(value = 1, message = "Capacity must be at least 1")
        Integer capacity
) {
}