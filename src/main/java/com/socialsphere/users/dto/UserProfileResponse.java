package com.socialsphere.users.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String username,
        String email,
        String role,
        LocalDateTime createdAt
) {
}
