package com.smarterp.voucher.dto;

import com.smarterp.voucher.entity.EntryType;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record VoucherItemResponse(
        Long id,
        Long ledgerId,
        Long stockItemId,
        BigDecimal quantity,
        BigDecimal rate,
        BigDecimal amount,
        EntryType entryType
) {
}
