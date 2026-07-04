package com.smarterp.report.dto;

import com.smarterp.voucher.entity.VoucherType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LedgerStatementRow(
        LocalDate voucherDate,
        String voucherNumber,
        VoucherType voucherType,
        String narration,
        BigDecimal amount
) {
}
