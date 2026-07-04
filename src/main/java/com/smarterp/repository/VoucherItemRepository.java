package com.smarterp.voucher.repository;

import com.smarterp.voucher.entity.VoucherItem;
import org.springframework.data.jpa.repository.JpaRepository;

/** Data access for {@link VoucherItem}; also backs the ledger delete-guard. */
public interface VoucherItemRepository extends JpaRepository<VoucherItem, Long> {

    /** True if any posted line references this ledger (used to block ledger deletion). */
    boolean existsByLedgerId(Long ledgerId);
}
