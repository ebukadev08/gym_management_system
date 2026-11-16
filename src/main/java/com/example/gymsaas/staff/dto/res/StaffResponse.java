package com.example.gymsaas.staff.dto.res;

import java.util.UUID;

public record StaffResponse(
        UUID userId,
        String email,
        String firstName,
        String lastName,
        String role,
        String jobTitle
) {
}