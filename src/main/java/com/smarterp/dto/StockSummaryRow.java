package com.smarterp.report.dto;

import java.math.BigDecimal;

/**
 * One stock item's summary line. stockValue = quantity * purchasePrice (computed
 * in JPQL). lowStock is derived (not stored) to avoid a CASE in the query.
 */
public record StockSummaryRow(
        String itemCode,
        String itemName,
        BigDecimal quantity,
        BigDecimal reorderLevel,
        BigDecimal stockValue
) {
    public boolean lowStock() {
        return quantity.compareTo(reorderLevel) <= 0;
    }
}
