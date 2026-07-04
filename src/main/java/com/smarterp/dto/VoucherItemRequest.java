package com.smarterp.voucher.dto;

import com.smarterp.voucher.entity.EntryType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * One requested voucher line. amount is optional: if quantity and rate are both
 * supplied it is computed as quantity*rate; otherwise the supplied amount is used.
 * stockItemId is required only for lines that should move inventory; entryType is
 * used by JOURNAL vouchers to set debit/credit direction.
 */
public record VoucherItemRequest(

        @NotNull(message = "ledgerId is required for every line")
        Long ledgerId,

        Long stockItemId,

        @PositiveOrZero(message = "Quantity cannot be negative")
        BigDecimal quantity,

        @PositiveOrZero(message = "Rate cannot be negative")
        BigDecimal rate,

        @PositiveOrZero(message = "Amount cannot be negative")
        BigDecimal amount,

        EntryType entryType
) {
}
