package com.smarterp.ledger.dto;

import com.smarterp.ledger.entity.LedgerType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Create/update payload for a ledger. ledgerCode, currentBalance, active status,
 * the owning company and audit fields are all managed server-side and are never
 * accepted from the client.
 *
 * openingBalance is optional and defaults to zero; on create it seeds currentBalance.
 */
public record LedgerRequest(

        @NotBlank(message = "Ledger name is required")
        @Size(max = 150, message = "Ledger name must be at most 150 characters")
        String ledgerName,

        @NotNull(message = "Ledger type is required")
        LedgerType ledgerType,

        @Digits(integer = 17, fraction = 2, message = "Opening balance must have at most 17 digits and 2 decimals")
        BigDecimal openingBalance,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description
) {
}
