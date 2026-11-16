package com.example.gymsaas.staff.dto.req;

import jakarta.validation.constraints.NotBlank;

public record AssignRoleRequest(

        @NotBlank(message = "Role is required")
        String role
) {
}