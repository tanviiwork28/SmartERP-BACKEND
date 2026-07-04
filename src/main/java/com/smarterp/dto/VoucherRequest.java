package com.smarterp.voucher.dto;

import com.smarterp.voucher.entity.VoucherType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * Create payload for a voucher. voucherNumber, totalAmount and status are
 * server-managed. At least one line is required (mirrors the business rule).
 */
public record VoucherRequest(

        @NotNull(message = "Voucher date is required")
        LocalDate voucherDate,

        @NotNull(message = "Voucher type is required")
        VoucherType voucherType,

        @Size(max = 60, message = "Reference number must be at most 60 characters")
        String referenceNumber,

        @Size(max = 1000, message = "Narration must be at most 1000 characters")
        String narration,

        @NotEmpty(message = "A voucher must have at least one item")
        @Valid
        List<VoucherItemRequest> items
) {
}
