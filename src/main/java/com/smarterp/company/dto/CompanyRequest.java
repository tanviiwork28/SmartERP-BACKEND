package com.smarterp.company.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Create/update payload for a company. companyCode, owner, active status and
 * audit fields are never accepted from the client — they are managed server-side.
 *
 * GST/PAN are optional (a new business may be unregistered) but, when present,
 * must match the Indian formats and be unique. Cross-field rule (FY end after
 * start) is enforced in the service layer.
 */
public record CompanyRequest(

        @NotBlank(message = "Company name is required")
        @Size(max = 150, message = "Company name must be at most 150 characters")
        String companyName,

        @Pattern(
                regexp = "^$|^[0-9]{2}[A-Za-z]{5}[0-9]{4}[A-Za-z][0-9A-Za-z][Zz][0-9A-Za-z]$",
                message = "GST number must be a valid 15-character GSTIN")
        String gstNumber,

        @Pattern(
                regexp = "^$|^[A-Za-z]{5}[0-9]{4}[A-Za-z]$",
                message = "PAN number must be a valid 10-character PAN")
        String panNumber,

        @Size(max = 200) String addressLine1,
        @Size(max = 200) String addressLine2,
        @Size(max = 80) String city,
        @Size(max = 80) String state,
        @Size(max = 80) String country,

        @Pattern(regexp = "^$|^[0-9]{6}$", message = "Pincode must be 6 digits")
        String pincode,

        @Pattern(regexp = "^$|^[0-9+\\-\\s]{7,15}$", message = "Phone must be 7-15 chars (digits, +, -, space)")
        String phone,

        @Email(message = "Email must be a valid address")
        @Size(max = 180)
        String email,

        @NotNull(message = "Financial year start date is required")
        LocalDate financialYearStart,

        @NotNull(message = "Financial year end date is required")
        LocalDate financialYearEnd
) {
}
