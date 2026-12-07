package com.kodama.ai.dto.response;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        String fullName,
        String role
) {}
