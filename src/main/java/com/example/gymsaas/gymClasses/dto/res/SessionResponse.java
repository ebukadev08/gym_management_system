package com.example.gymsaas.gymClasses.dto.res;

import java.time.Instant;
import java.util.UUID;

public record SessionResponse(
        UUID id,
        UUID classId,
        String className,
        Instant startsAt,
        Instant endsAt,
        String location,
        String status
) {
}