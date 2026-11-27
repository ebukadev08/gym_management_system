package com.example.gymsaas.gymClasses.dto.res;

import java.util.UUID;

public record TrainerResponse(
        UUID trainerId,
        UUID userId,
        String firstName,
        String lastName,
        String email,
        String specialization
) {
}