package com.smarterp.company.service;

import com.smarterp.company.dto.CompanyRequest;
import com.smarterp.company.dto.CompanyResponse;

import java.util.List;

/**
 * Company management operations. Every method is scoped to an owner id so a
 * user can only ever operate on their own companies.
 */
public interface CompanyService {

    CompanyResponse create(Long ownerId, CompanyRequest request);

    List<CompanyResponse> getAllForOwner(Long ownerId);

    CompanyResponse getById(Long ownerId, Long companyId);

    CompanyResponse update(Long ownerId, Long companyId, CompanyRequest request);

    void delete(Long ownerId, Long companyId);

    CompanyResponse activate(Long ownerId, Long companyId);

    CompanyResponse deactivate(Long ownerId, Long companyId);
}
