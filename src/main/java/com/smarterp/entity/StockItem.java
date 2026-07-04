package com.smarterp.inventory.entity;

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
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * A tracked inventory item belonging to a {@link Company}. itemCode is
 * system-generated (ITM0001, ...) and unique within the company. quantity is
 * moved only by Purchase/Sales voucher postings (never edited directly). unit
 * and an optional stockGroup extend the spec's field list so items can be
 * measured and categorised.
 */
@Entity
@Table(
        name = "stock_items",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_stock_items_company_code", columnNames = {"company_id", "item_code"}),
                @UniqueConstraint(name = "uk_stock_items_company_sku", columnNames = {"company_id", "sku"})
        }
)
@Getter
@Setter
public class StockItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_code", nullable = false, updatable = false, length = 20)
    private String itemCode;

    @Column(name = "item_name", nullable = false, length = 150)
    private String itemName;

    @Column(name = "sku", length = 60)
    private String sku;

    @Column(name = "hsn_code", length = 15)
    private String hsnCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "unit", nullable = false, length = 10)
    private Unit unit;

    @Column(name = "purchase_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal purchasePrice = BigDecimal.ZERO;

    @Column(name = "selling_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal sellingPrice = BigDecimal.ZERO;

    @Column(name = "gst_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRate = BigDecimal.ZERO;

    @Column(name = "quantity", nullable = false, precision = 19, scale = 3)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "reorder_level", nullable = false, precision = 19, scale = 3)
    private BigDecimal reorderLevel = BigDecimal.ZERO;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_stock_items_company"))
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_group_id",
            foreignKey = @ForeignKey(name = "fk_stock_items_group"))
    private StockGroup stockGroup;
}
