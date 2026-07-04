package com.smarterp.voucher.entity;

/**
 * The five supported voucher types. Each carries the prefix and dedicated
 * PostgreSQL sequence used to generate its human-readable number
 * (PUR0001, SAL0001, PAY0001, REC0001, JRN0001).
 */
public enum VoucherType {
    PURCHASE("PUR", "voucher_pur_seq"),
    SALES("SAL", "voucher_sal_seq"),
    PAYMENT("PAY", "voucher_pay_seq"),
    RECEIPT("REC", "voucher_rec_seq"),
    JOURNAL("JRN", "voucher_jrn_seq");

    private final String prefix;
    private final String sequenceName;

    VoucherType(String prefix, String sequenceName) {
        this.prefix = prefix;
        this.sequenceName = sequenceName;
    }

    public String getPrefix() {
        return prefix;
    }

    public String getSequenceName() {
        return sequenceName;
    }
}
