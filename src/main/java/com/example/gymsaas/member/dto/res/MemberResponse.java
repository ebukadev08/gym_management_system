package com.example.gymsaas.member.dto.res;

import java.util.UUID;

public record MemberResponse(
        UUID memberId,
        UUID userId,
        String email,
        String firstName,
        String lastName,
        String phone
) {
}