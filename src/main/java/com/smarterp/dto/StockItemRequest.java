package com.smarterp.inventory.dto;

import com.smarterp.inventory.entity.Unit;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Create/update payload for a stock item. itemCode and active are server-managed.
 * quantity is treated as the OPENING quantity on create and is ignored on update
 * (stock moves only via Purchase/Sales vouchers).
 */
public record StockItemRequest(

        @NotBlank(message = "Item name is required")
        @Size(max = 150) String itemName,

        @Size(max = 60) String sku,

        @Size(max = 15) String hsnCode,

        @NotNull(message = "Unit is required")
        Unit unit,

        @NotNull @PositiveOrZero @Digits(integer = 17, fraction = 2)
        BigDecimal purchasePrice,

        @NotNull @PositiveOrZero @Digits(integer = 17, fraction = 2)
        BigDecimal sellingPrice,

        @NotNull @PositiveOrZero @DecimalMax(value = "100.0", message = "GST rate cannot exceed 100%")
        @Digits(integer = 3, fraction = 2)
        BigDecimal gstRate,

        @PositiveOrZero @Digits(integer = 16, fraction = 3)
        BigDecimal quantity,

        @PositiveOrZero @Digits(integer = 16, fraction = 3)
        BigDecimal reorderLevel,

        Long stockGroupId
) {
}
