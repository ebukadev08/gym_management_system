package com.example.gymsaas.gymClasses.dto.res;

import java.util.UUID;

public record GymClassResponse(
        UUID id,
        String name,
        String description,
        Integer capacity
) {
}