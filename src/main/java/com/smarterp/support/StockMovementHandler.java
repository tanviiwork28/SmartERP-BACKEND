package com.smarterp.voucher.support;

import com.smarterp.voucher.entity.VoucherType;

import java.math.BigDecimal;
import java.util.List;

/**
 * Port through which the voucher module asks inventory to move stock when a
 * PURCHASE/SALES voucher is posted or reversed — without depending on the
 * (later-built) inventory module.
 *
 * The inventory module (Phase 2) supplies the implementing bean; until then,
 * {@code VoucherServiceImpl} falls back to a no-op, so vouchers still post.
 */
public interface StockMovementHandler {

    /** Apply stock changes for a newly posted voucher. */
    void applyMovements(Long companyId, VoucherType type, List<StockLine> lines);

    /** Reverse stock changes when a voucher is cancelled/deleted. */
    void reverseMovements(Long companyId, VoucherType type, List<StockLine> lines);

    /** A stock-affecting line: which item and how much. */
    record StockLine(Long stockItemId, BigDecimal quantity) {
    }
}
