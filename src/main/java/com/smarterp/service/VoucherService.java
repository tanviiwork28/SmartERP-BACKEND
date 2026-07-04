package com.smarterp.voucher.service;

import com.smarterp.voucher.dto.VoucherRequest;
import com.smarterp.voucher.dto.VoucherResponse;
import com.smarterp.voucher.entity.VoucherType;

import java.util.List;

/**
 * Voucher operations, scoped to (ownerId, companyId). Posting a voucher applies
 * ledger-balance and/or stock effects; deleting it reverses them.
 */
public interface VoucherService {

    VoucherResponse create(Long ownerId, Long companyId, VoucherRequest request);

    List<VoucherResponse> getAll(Long ownerId, Long companyId, VoucherType type);

    VoucherResponse getById(Long ownerId, Long companyId, Long voucherId);

    void delete(Long ownerId, Long companyId, Long voucherId);
}
