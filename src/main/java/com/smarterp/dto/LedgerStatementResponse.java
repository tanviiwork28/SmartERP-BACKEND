package com.smarterp.report.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record LedgerStatementResponse(
        Long ledgerId,
        String ledgerCode,
        String ledgerName,
        BigDecimal openingBalance,
        BigDecimal currentBalance,
        List<LedgerStatementRow> entries
) {
}
