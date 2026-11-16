package com.example.gymsaas.staff.dto.req;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record OnboardStaffRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid")
        String email,

        @NotBlank(message = "First name is required")
        String firstName,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotBlank(message = "Thunder ID is required")
        String externalIdentityId,

        @NotBlank(message = "Role is required")
        String role,

        String jobTitle
) {
}