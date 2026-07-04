package com.smarterp.voucher.entity;

import com.smarterp.common.entity.BaseEntity;
import com.smarterp.company.entity.Company;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * An accounting voucher belonging to exactly one {@link Company} and owning one
 * or more {@link VoucherItem} lines. voucherNumber is system-generated and unique
 * within the company. totalAmount is derived from the line amounts at posting time.
 */
@Entity
@Table(
        name = "vouchers",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_vouchers_company_number", columnNames = {"company_id", "voucher_number"})
)
@Getter
@Setter
public class Voucher extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "voucher_number", nullable = false, updatable = false, length = 20)
    private String voucherNumber;

    @Column(name = "voucher_date", nullable = false)
    private LocalDate voucherDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "voucher_type", nullable = false, updatable = false, length = 20)
    private VoucherType voucherType;

    @Column(name = "reference_number", length = 60)
    private String referenceNumber;

    @Column(name = "narration", length = 1000)
    private String narration;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private VoucherStatus status = VoucherStatus.POSTED;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_vouchers_company"))
    private Company company;

    @OneToMany(mappedBy = "voucher", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "line_no")
    private List<VoucherItem> items = new ArrayList<>();

    /** Adds a line and keeps both sides of the association in sync. */
    public void addItem(VoucherItem item) {
        item.setVoucher(this);
        this.items.add(item);
    }
}
