package com.example.gymsaas.equipment.dto.res;

import java.time.LocalDate;
import java.util.UUID;

public record EquipmentResponse(
        UUID id,
        String name,
        UUID categoryId,
        String categoryName,
        String serialNumber,
        String status,
        LocalDate purchasedAt
) {
}