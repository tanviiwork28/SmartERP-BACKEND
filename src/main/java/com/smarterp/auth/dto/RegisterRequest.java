package com.smarterp.auth.dto;

import com.smarterp.user.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Registration payload. Validated with Bean Validation annotations;
 * failures are turned into a 400 by GlobalExceptionHandler.
 * 'roles' is optional — if absent, the user gets the default USER role.
 */
public record RegisterRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 120, message = "Full name must be at most 120 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid address")
        @Size(max = 180)
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be 8-72 characters")
        String password,

        Set<Role> roles
) {
}
