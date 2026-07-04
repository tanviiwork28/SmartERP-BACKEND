package com.smarterp.ledger.repository;

import com.smarterp.ledger.entity.Ledger;
import com.smarterp.ledger.entity.LedgerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Data access for {@link Ledger}. All finders are company-scoped so ledgers
 * never leak across companies.
 */
public interface LedgerRepository extends JpaRepository<Ledger, Long> {

    List<Ledger> findByCompanyId(Long companyId);

    Optional<Ledger> findByIdAndCompanyId(Long id, Long companyId);

    boolean existsByCompanyIdAndLedgerNameIgnoreCase(Long companyId, String ledgerName);

    boolean existsByCompanyIdAndLedgerNameIgnoreCaseAndIdNot(Long companyId, String ledgerName, Long id);

    /**
     * Flexible search within a company. Both filters are optional:
     *  - name: case-insensitive "contains" match on ledgerName
     *  - type: exact LedgerType match
     */
    @Query("""
            SELECT l FROM Ledger l
            WHERE l.company.id = :companyId
              AND (:name IS NULL OR LOWER(l.ledgerName) LIKE LOWER(CONCAT('%', :name, '%')))
              AND (:type IS NULL OR l.ledgerType = :type)
            ORDER BY l.ledgerName ASC
            """)
    List<Ledger> search(@Param("companyId") Long companyId,
                        @Param("name") String name,
                        @Param("type") LedgerType type);
}
