package com.socialsphere.auth.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        String message
) {
}
