package com.smarterp.ledger.entity;

import com.smarterp.common.entity.BaseEntity;
import com.smarterp.company.entity.Company;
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
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * A ledger account belonging to exactly one {@link Company}. Vouchers (Module 5+)
 * post debits/credits against ledgers and move {@code currentBalance};
 * {@code openingBalance} seeds it at creation time.
 *
 * Uniqueness:
 *  - ledgerCode is system-generated (LED0001, ...) and unique within a company.
 *  - ledgerName is unique within a company (enforced case-insensitively in the service,
 *    with a DB-level exact-match backstop).
 */
@Entity
@Table(
        name = "ledgers",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_ledgers_company_code", columnNames = {"company_id", "ledger_code"}),
                @UniqueConstraint(name = "uk_ledgers_company_name", columnNames = {"company_id", "ledger_name"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ledger extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ledger_code", nullable = false, updatable = false, length = 20)
    private String ledgerCode;

    @Column(name = "ledger_name", nullable = false, length = 150)
    private String ledgerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "ledger_type", nullable = false, length = 20)
    private LedgerType ledgerType;

    @Column(name = "opening_balance", nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal openingBalance = BigDecimal.ZERO;

    /** System-managed: seeded from openingBalance, then moved by voucher postings. */
    @Column(name = "current_balance", nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal currentBalance = BigDecimal.ZERO;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ledgers_company"))
    private Company company;
}
