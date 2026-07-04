package com.smarterp.company.entity;

import com.smarterp.common.entity.BaseEntity;
import com.smarterp.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import java.time.LocalDate;

/**
 * A business entity owned by a {@link User}. Every future ledger, stock item,
 * voucher and report will reference a Company, so this is the tenant root for
 * all accounting data.
 *
 * companyCode is system-generated (CMP0001, CMP0002, ...) and unique.
 * gstNumber and panNumber are unique when present (nullable -> multiple NULLs allowed in Postgres).
 */
@Entity
@Table(
        name = "companies",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_companies_code", columnNames = "company_code"),
                @UniqueConstraint(name = "uk_companies_gst", columnNames = "gst_number"),
                @UniqueConstraint(name = "uk_companies_pan", columnNames = "pan_number")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Auto-generated, e.g. CMP0001. Never set by the client. */
    @Column(name = "company_code", nullable = false, updatable = false, length = 20)
    private String companyCode;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;

    @Column(name = "gst_number", length = 15)
    private String gstNumber;

    @Column(name = "pan_number", length = 10)
    private String panNumber;

    @Column(name = "address_line1", length = 200)
    private String addressLine1;

    @Column(name = "address_line2", length = 200)
    private String addressLine2;

    @Column(name = "city", length = 80)
    private String city;

    @Column(name = "state", length = 80)
    private String state;

    @Column(name = "country", length = 80)
    private String country;

    @Column(name = "pincode", length = 10)
    private String pincode;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 180)
    private String email;

    @Column(name = "financial_year_start", nullable = false)
    private LocalDate financialYearStart;

    @Column(name = "financial_year_end", nullable = false)
    private LocalDate financialYearEnd;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;

    /** The single owning user. Unidirectional ManyToOne keeps the User entity lean. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_companies_owner"))
    private User owner;
}
