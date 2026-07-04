package com.smarterp.report.dto;

import com.smarterp.ledger.entity.LedgerType;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record TrialBalanceRow(
        String ledgerCode,
        String ledgerName,
        LedgerType ledgerType,
        BigDecimal debit,
        BigDecimal credit
) {
}
