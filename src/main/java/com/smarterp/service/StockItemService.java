package com.smarterp.inventory.service;

import com.smarterp.inventory.dto.StockItemRequest;
import com.smarterp.inventory.dto.StockItemResponse;

import java.util.List;

public interface StockItemService {
    StockItemResponse create(Long ownerId, Long companyId, StockItemRequest request);
    List<StockItemResponse> getAll(Long ownerId, Long companyId);
    StockItemResponse getById(Long ownerId, Long companyId, Long itemId);
    StockItemResponse update(Long ownerId, Long companyId, Long itemId, StockItemRequest request);
    void delete(Long ownerId, Long companyId, Long itemId);
    List<StockItemResponse> getLowStock(Long ownerId, Long companyId);
}
