package com.smarterp.report.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record TrialBalanceResponse(
        List<TrialBalanceRow> rows,
        BigDecimal totalDebit,
        BigDecimal totalCredit
) {
}
