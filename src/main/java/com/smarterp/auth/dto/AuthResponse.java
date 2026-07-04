package com.smarterp.auth.dto;

import com.smarterp.user.dto.UserResponse;
import lombok.Builder;

/**
 * Returned by both register and login: the bearer token plus the user profile.
 */
@Builder
public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInMs,
        UserResponse user
) {
}
