package com.smarterp.report.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record GstSummaryResponse(
        List<GstSummaryRow> rows,
        BigDecimal totalTaxableValue,
        BigDecimal totalGstAmount
) {
}
