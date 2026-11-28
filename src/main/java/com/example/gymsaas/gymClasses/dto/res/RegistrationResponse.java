package com.example.gymsaas.gymClasses.dto.res;

import java.time.Instant;
import java.util.UUID;

public record RegistrationResponse(
        UUID registrationId,
        UUID sessionId,
        String className,
        Instant startsAt,
        UUID memberId,
        String memberName,
        String status,
        Instant registeredAt
) {
}