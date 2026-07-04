package com.smarterp.inventory.dto;

import com.smarterp.inventory.entity.Unit;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;

@Builder
public record StockItemResponse(
        Long id,
        String itemCode,
        String itemName,
        String sku,
        String hsnCode,
        Unit unit,
        BigDecimal purchasePrice,
        BigDecimal sellingPrice,
        BigDecimal gstRate,
        BigDecimal quantity,
        BigDecimal reorderLevel,
        boolean lowStock,
        boolean active,
        Long companyId,
        Long stockGroupId,
        String stockGroupName,
        Instant createdAt,
        Instant updatedAt
) {
}
