package com.smarterp.inventory.integration;

import com.smarterp.exception.BadRequestException;
import com.smarterp.exception.ResourceNotFoundException;
import com.smarterp.inventory.entity.StockItem;
import com.smarterp.inventory.repository.StockItemRepository;
import com.smarterp.voucher.entity.VoucherType;
import com.smarterp.voucher.support.StockMovementHandler;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implements the voucher module's {@link StockMovementHandler} port. Registering
 * this bean activates real inventory movement on voucher posting (the voucher
 * module falls back to a no-op when it's absent).
 *
 * Direction:
 *   PURCHASE -> stock increases
 *   SALES    -> stock decreases (blocked if it would go negative)
 * Reversal (voucher delete) applies the opposite direction.
 *
 * Runs inside the voucher's transaction, so any negative-stock rejection rolls
 * back the entire voucher atomically.
 */
@Component
public class InventoryStockMovementHandler implements StockMovementHandler {

    private final StockItemRepository stockItemRepository;

    public InventoryStockMovementHandler(StockItemRepository stockItemRepository) {
        this.stockItemRepository = stockItemRepository;
    }

    @Override
    public void applyMovements(Long companyId, VoucherType type, List<StockLine> lines) {
        boolean increase = (type == VoucherType.PURCHASE);
        for (StockLine line : lines) {
            adjust(companyId, line, increase);
        }
    }

    @Override
    public void reverseMovements(Long companyId, VoucherType type, List<StockLine> lines) {
        // Reverse: a purchase reversal decreases stock; a sales reversal increases it.
        boolean increase = (type == VoucherType.SALES);
        for (StockLine line : lines) {
            adjust(companyId, line, increase);
        }
    }

    private void adjust(Long companyId, StockLine line, boolean increase) {
        StockItem item = stockItemRepository.findByIdAndCompanyId(line.stockItemId(), companyId)
                .orElseThrow(() -> new ResourceNotFoundException("StockItem", "id", line.stockItemId()));

        BigDecimal delta = increase ? line.quantity() : line.quantity().negate();
        BigDecimal updated = item.getQuantity().add(delta);

        if (updated.signum() < 0) {   // Rule: prevent negative stock
            throw new BadRequestException(
                    "Insufficient stock for item " + item.getItemCode()
                            + " (have " + item.getQuantity() + ", need " + line.quantity() + ")");
        }
        item.setQuantity(updated);    // managed entity -> flushed within the voucher transaction
    }
}
