package com.smarterp.ledger.service;

import com.smarterp.ledger.dto.LedgerRequest;
import com.smarterp.ledger.dto.LedgerResponse;
import com.smarterp.ledger.entity.LedgerType;

import java.util.List;

/**
 * Ledger operations, scoped to (ownerId, companyId). The owner is verified to
 * own the company before any ledger access, so ledgers are doubly isolated.
 */
public interface LedgerService {

    LedgerResponse create(Long ownerId, Long companyId, LedgerRequest request);

    List<LedgerResponse> getAll(Long ownerId, Long companyId);

    LedgerResponse getById(Long ownerId, Long companyId, Long ledgerId);

    LedgerResponse update(Long ownerId, Long companyId, Long ledgerId, LedgerRequest request);

    void delete(Long ownerId, Long companyId, Long ledgerId);

    List<LedgerResponse> search(Long ownerId, Long companyId, String name, LedgerType type);
}
