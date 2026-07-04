package com.smarterp.voucher.entity;

/**
 * Debit/Credit direction for a voucher line. Used primarily by JOURNAL
 * vouchers to decide how a line moves the referenced ledger balance.
 */
public enum EntryType {
    DEBIT,
    CREDIT
}
