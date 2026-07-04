package com.smarterp.company.dto;

import lombok.Builder;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Read-only view of a company. Exposes the owner by id + name only (never the
 * full User entity), plus the generated companyCode and audit metadata.
 */
@Builder
public record CompanyResponse(
        Long id,
        String companyCode,
        String companyName,
        String gstNumber,
        String panNumber,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String country,
        String pincode,
        String phone,
        String email,
        LocalDate financialYearStart,
        LocalDate financialYearEnd,
        boolean active,
        Long ownerId,
        String ownerName,
        Instant createdAt,
        Instant updatedAt
) {
}
