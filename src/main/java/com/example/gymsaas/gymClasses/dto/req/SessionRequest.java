package com.example.gymsaas.gymClasses.dto.req;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record SessionRequest(

        @NotNull(message = "Start time is required")
        @Future(message = "Start time must be in the future")
        Instant startsAt,

        @NotNull(message = "End time is required")
        Instant endsAt,

        @Size(max = 150, message = "Location is too long")
        String location
) {
}