package com.smarterp.inventory.repository;

import com.smarterp.inventory.entity.StockItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StockItemRepository extends JpaRepository<StockItem, Long> {

    List<StockItem> findByCompanyId(Long companyId);

    Optional<StockItem> findByIdAndCompanyId(Long id, Long companyId);

    boolean existsByCompanyIdAndSkuIgnoreCase(Long companyId, String sku);

    boolean existsByCompanyIdAndSkuIgnoreCaseAndIdNot(Long companyId, String sku, Long id);

    /** Low-stock alert: items at or below their reorder level. */
    @Query("""
            SELECT s FROM StockItem s
            WHERE s.company.id = :companyId
              AND s.quantity <= s.reorderLevel
            ORDER BY s.itemName ASC
            """)
    List<StockItem> findLowStock(@Param("companyId") Long companyId);
}
