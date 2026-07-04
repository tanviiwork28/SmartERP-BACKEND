package com.smarterp.ledger.dto;

import com.smarterp.ledger.entity.LedgerType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Read-only view of a ledger. Exposes both balances and the owning company by
 * id + name; the Company and Ledger entities are never serialized directly.
 */
@Builder
public record LedgerResponse(
        Long id,
        String ledgerCode,
        String ledgerName,
        LedgerType ledgerType,
        BigDecimal openingBalance,
        BigDecimal currentBalance,
        String description,
        boolean active,
        Long companyId,
        String companyName,
        Instant createdAt,
        Instant updatedAt
) {
}
