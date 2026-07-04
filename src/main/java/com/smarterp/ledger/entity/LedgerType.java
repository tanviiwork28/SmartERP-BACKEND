package com.smarterp.ledger.entity;

/**
 * Accounting classification of a ledger account. Drives how the ledger behaves
 * in reports and which voucher types may post against it (used from Module 5+).
 */
public enum LedgerType {
    CUSTOMER,
    SUPPLIER,
    BANK,
    CASH,
    EXPENSE,
    INCOME,
    GST
}
