package com.smarterp.voucher.entity;

import com.smarterp.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * A single line of a {@link Voucher}.
 *
 * ledgerId references a Ledger (kept as a plain id per the module spec rather
 * than a hard FK, so vouchers stay decoupled from ledger internals). stockItemId
 * is optional and links a line to a stock item so PURCHASE/SALES vouchers can move
 * inventory (Phase 2). entryType (DEBIT/CREDIT) drives ledger direction for JOURNAL
 * vouchers. amount is quantity*rate when both are present, else the supplied amount.
 */
@Entity
@Table(name = "voucher_items")
@Getter
@Setter
public class VoucherItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ledger_id", nullable = false)
    private Long ledgerId;

    @Column(name = "stock_item_id")
    private Long stockItemId;

    @Column(name = "quantity", precision = 19, scale = 3)
    private BigDecimal quantity;

    @Column(name = "rate", precision = 19, scale = 2)
    private BigDecimal rate;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", length = 10)
    private EntryType entryType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "voucher_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_voucher_items_voucher"))
    private Voucher voucher;
}
