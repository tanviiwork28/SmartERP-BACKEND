package com.smarterp.inventory.service;

import com.smarterp.inventory.dto.StockGroupRequest;
import com.smarterp.inventory.dto.StockGroupResponse;

import java.util.List;

public interface StockGroupService {
    StockGroupResponse create(Long ownerId, Long companyId, StockGroupRequest request);
    List<StockGroupResponse> getAll(Long ownerId, Long companyId);
    StockGroupResponse getById(Long ownerId, Long companyId, Long groupId);
    StockGroupResponse update(Long ownerId, Long companyId, Long groupId, StockGroupRequest request);
    void delete(Long ownerId, Long companyId, Long groupId);
}
