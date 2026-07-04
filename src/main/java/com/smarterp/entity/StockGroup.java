package com.smarterp.inventory.entity;

import com.smarterp.common.entity.BaseEntity;
import com.smarterp.company.entity.Company;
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
import lombok.Getter;
import lombok.Setter;

/**
 * A category that groups stock items, scoped to a {@link Company}.
 * groupName is unique within a company.
 */
@Entity
@Table(
        name = "stock_groups",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_stock_groups_company_name", columnNames = {"company_id", "group_name"})
)
@Getter
@Setter
public class StockGroup extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "group_name", nullable = false, length = 120)
    private String groupName;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_stock_groups_company"))
    private Company company;
}
