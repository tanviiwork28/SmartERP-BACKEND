package com.smarterp.voucher.entity;

/**
 * Lifecycle status of a voucher. Vouchers are created as POSTED (their ledger
 * and stock effects are applied immediately); CANCELLED is set when reversed.
 */
public enum VoucherStatus {
    DRAFT,
    POSTED,
    CANCELLED
}
