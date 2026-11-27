package com.example.gymsaas.gymClasses.dto.req;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignTrainerRequest(

        @NotNull(message = "Trainer id is required")
        UUID trainerId
) {
}