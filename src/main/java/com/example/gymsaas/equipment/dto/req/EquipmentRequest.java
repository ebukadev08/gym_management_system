package com.example.gymsaas.equipment.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record EquipmentRequest(

        @NotBlank(message = "Equipment name is required")
        @Size(max = 150, message = "Equipment name is too long")
        String name,

        UUID categoryId,

        @Size(max = 100, message = "Serial number is too long")
        String serialNumber,

        @PastOrPresent(message = "Purchase date cannot be in the future")
        LocalDate purchasedAt
) {
}