package com.smarterp.voucher.integration;

import com.smarterp.ledger.support.LedgerUsageChecker;
import com.smarterp.voucher.repository.VoucherItemRepository;
import org.springframework.stereotype.Component;

/**
 * Implements the ledger module's {@link LedgerUsageChecker} port: a ledger has
 * transactions if any voucher line references it. Registering this bean
 * automatically activates the "cannot delete ledger with transactions" rule that
 * the ledger module left as a no-op (resolved there via ObjectProvider).
 */
@Component
public class VoucherLedgerUsageChecker implements LedgerUsageChecker {

    private final VoucherItemRepository voucherItemRepository;

    public VoucherLedgerUsageChecker(VoucherItemRepository voucherItemRepository) {
        this.voucherItemRepository = voucherItemRepository;
    }

    @Override
    public boolean hasTransactions(Long ledgerId) {
        return voucherItemRepository.existsByLedgerId(ledgerId);
    }
}
