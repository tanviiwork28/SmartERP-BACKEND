package com.smarterp.report.dto;

import com.smarterp.ledger.entity.LedgerType;

import java.math.BigDecimal;

/** Internal JPQL projection: a ledger's current balance, used to build the trial balance. */
public record LedgerBalanceRow(
        String ledgerCode,
        String ledgerName,
        LedgerType ledgerType,
        BigDecimal balance
) {
}
