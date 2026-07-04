package com.smarterp.report.dto;

import java.math.BigDecimal;

/**
 * GST snapshot for one tax rate, aggregated across stock items:
 * taxableValue = sum(quantity * sellingPrice); gstAmount = taxableValue * rate%.
 */
public record GstSummaryRow(
        BigDecimal gstRate,
        Long itemCount,
        BigDecimal taxableValue,
        BigDecimal gstAmount
) {
}
