package com.smarterp.inventory.repository;

import com.smarterp.inventory.entity.StockGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockGroupRepository extends JpaRepository<StockGroup, Long> {

    List<StockGroup> findByCompanyId(Long companyId);

    Optional<StockGroup> findByIdAndCompanyId(Long id, Long companyId);

    boolean existsByCompanyIdAndGroupNameIgnoreCase(Long companyId, String groupName);

    boolean existsByCompanyIdAndGroupNameIgnoreCaseAndIdNot(Long companyId, String groupName, Long id);
}
