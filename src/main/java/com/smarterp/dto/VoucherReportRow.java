package com.smarterp.report.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A single voucher line in a purchase or sales report. */
public record VoucherReportRow(
        String voucherNumber,
        LocalDate voucherDate,
        String referenceNumber,
        BigDecimal totalAmount
) {
}
