package com.example.gymsaas.gymClasses.dto.res;

import java.time.Instant;
import java.util.UUID;

public record TrainerAssignmentResponse(
        UUID assignmentId,
        UUID sessionId,
        UUID trainerId,
        String trainerName,
        Instant assignedAt,
        Instant unassignedAt
) {
}