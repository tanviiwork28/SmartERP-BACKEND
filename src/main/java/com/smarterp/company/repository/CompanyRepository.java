package com.smarterp.company.repository;

import com.smarterp.company.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Data access for {@link Company}. All owner-scoped finders enforce that a
 * user can only ever see or touch their own companies.
 */
public interface CompanyRepository extends JpaRepository<Company, Long> {

    List<Company> findByOwnerId(Long ownerId);

    Optional<Company> findByIdAndOwnerId(Long id, Long ownerId);

    long countByOwnerId(Long ownerId);

    // Uniqueness on create
    boolean existsByGstNumberIgnoreCase(String gstNumber);

    boolean existsByPanNumberIgnoreCase(String panNumber);

    // Uniqueness on update (exclude the record being edited)
    boolean existsByGstNumberIgnoreCaseAndIdNot(String gstNumber, Long id);

    boolean existsByPanNumberIgnoreCaseAndIdNot(String panNumber, Long id);
}
