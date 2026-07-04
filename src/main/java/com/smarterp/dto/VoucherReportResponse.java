package com.smarterp.report.dto;

import com.smarterp.voucher.entity.VoucherType;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record VoucherReportResponse(
        VoucherType voucherType,
        List<VoucherReportRow> rows,
        BigDecimal grandTotal
) {
}
