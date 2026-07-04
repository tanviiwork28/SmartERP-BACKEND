package com.smarterp.ledger.support;

/**
 * Port that tells the ledger module whether a ledger has any posted transactions,
 * without the ledger module depending on the (not-yet-built) voucher module.
 *
 * The voucher module (Module 5+) will provide a Spring bean implementing this,
 * backed by the voucher-entry repository. Until then, {@link com.smarterp.ledger.service.impl.LedgerServiceImpl}
 * falls back to a no-op that reports "no transactions" (see its constructor),
 * so deletion is unrestricted until real transactions can exist.
 */
public interface LedgerUsageChecker {

    boolean hasTransactions(Long ledgerId);
}
