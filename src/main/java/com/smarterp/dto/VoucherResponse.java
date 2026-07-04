package com.smarterp.voucher.dto;

import com.smarterp.voucher.entity.VoucherStatus;
import com.smarterp.voucher.entity.VoucherType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Builder
public record VoucherResponse(
        Long id,
        String voucherNumber,
        LocalDate voucherDate,
        VoucherType voucherType,
        String referenceNumber,
        String narration,
        BigDecimal totalAmount,
        VoucherStatus status,
        Long companyId,
        List<VoucherItemResponse> items,
        Instant createdAt,
        Instant updatedAt
) {
}
