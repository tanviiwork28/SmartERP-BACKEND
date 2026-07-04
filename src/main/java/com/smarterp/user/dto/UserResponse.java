package com.smarterp.user.dto;

import com.smarterp.user.entity.Role;
import lombok.Builder;

import java.time.Instant;
import java.util.Set;

/**
 * Read-only view of a user returned to clients. The entity is never exposed directly,
 * and the password hash is never included here.
 */
@Builder
public record UserResponse(
        Long id,
        String fullName,
        String email,
        boolean enabled,
        Set<Role> roles,
        Instant createdAt,
        Instant updatedAt
) {
}
