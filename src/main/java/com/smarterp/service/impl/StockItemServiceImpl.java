package com.smarterp.inventory.service.impl;

import com.smarterp.company.entity.Company;
import com.smarterp.company.repository.CompanyRepository;
import com.smarterp.exception.DuplicateResourceException;
import com.smarterp.exception.ResourceNotFoundException;
import com.smarterp.inventory.dto.StockItemRequest;
import com.smarterp.inventory.dto.StockItemResponse;
import com.smarterp.inventory.entity.StockGroup;
import com.smarterp.inventory.entity.StockItem;
import com.smarterp.inventory.mapper.StockItemMapper;
import com.smarterp.inventory.repository.StockGroupRepository;
import com.smarterp.inventory.repository.StockItemRepository;
import com.smarterp.inventory.service.StockItemService;
import com.smarterp.inventory.support.ItemCodeGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StockItemServiceImpl implements StockItemService {

    private final StockItemRepository stockItemRepository;
    private final StockGroupRepository stockGroupRepository;
    private final StockItemMapper stockItemMapper;
    private final CompanyRepository companyRepository;
    private final ItemCodeGenerator itemCodeGenerator;

    public StockItemServiceImpl(StockItemRepository stockItemRepository,
                                StockGroupRepository stockGroupRepository,
                                StockItemMapper stockItemMapper,
                                CompanyRepository companyRepository,
                                ItemCodeGenerator itemCodeGenerator) {
        this.stockItemRepository = stockItemRepository;
        this.stockGroupRepository = stockGroupRepository;
        this.stockItemMapper = stockItemMapper;
        this.companyRepository = companyRepository;
        this.itemCodeGenerator = itemCodeGenerator;
    }

    @Override
    @Transactional
    public StockItemResponse create(Long ownerId, Long companyId, StockItemRequest request) {
        Company company = loadOwnedCompany(ownerId, companyId);
        String sku = normalize(request.sku());
        if (sku != null && stockItemRepository.existsByCompanyIdAndSkuIgnoreCase(companyId, sku)) {
            throw new DuplicateResourceException("SKU already exists in this company: " + sku);
        }

        StockItem item = new StockItem();
        item.setItemName(request.itemName().trim());
        item.setSku(sku);
        item.setHsnCode(normalize(request.hsnCode()));
        item.setUnit(request.unit());
        item.setPurchasePrice(request.purchasePrice());
        item.setSellingPrice(request.sellingPrice());
        item.setGstRate(request.gstRate());
        item.setQuantity(request.quantity() != null ? request.quantity() : BigDecimal.ZERO); // opening stock
        item.setReorderLevel(request.reorderLevel() != null ? request.reorderLevel() : BigDecimal.ZERO);
        item.setActive(true);
        item.setItemCode(itemCodeGenerator.next());
        item.setCompany(company);
        item.setStockGroup(resolveGroup(companyId, request.stockGroupId()));

        return stockItemMapper.toResponse(stockItemRepository.save(item));
    }

    @Override
    public List<StockItemResponse> getAll(Long ownerId, Long companyId) {
        verifyCompanyOwnership(ownerId, companyId);
        return stockItemRepository.findByCompanyId(companyId).stream()
                .map(stockItemMapper::toResponse).toList();
    }

    @Override
    public StockItemResponse getById(Long ownerId, Long companyId, Long itemId) {
        verifyCompanyOwnership(ownerId, companyId);
        return stockItemMapper.toResponse(loadItem(companyId, itemId));
    }

    @Override
    @Transactional
    public StockItemResponse update(Long ownerId, Long companyId, Long itemId, StockItemRequest request) {
        verifyCompanyOwnership(ownerId, companyId);
        StockItem item = loadItem(companyId, itemId);

        String sku = normalize(request.sku());
        if (sku != null && stockItemRepository.existsByCompanyIdAndSkuIgnoreCaseAndIdNot(companyId, sku, itemId)) {
            throw new DuplicateResourceException("SKU already exists in this company: " + sku);
        }

        // quantity is intentionally NOT updated here — it moves only via vouchers.
        item.setItemName(request.itemName().trim());
        item.setSku(sku);
        item.setHsnCode(normalize(request.hsnCode()));
        item.setUnit(request.unit());
        item.setPurchasePrice(request.purchasePrice());
        item.setSellingPrice(request.sellingPrice());
        item.setGstRate(request.gstRate());
        if (request.reorderLevel() != null) {
            item.setReorderLevel(request.reorderLevel());
        }
        item.setStockGroup(resolveGroup(companyId, request.stockGroupId()));

        return stockItemMapper.toResponse(item);
    }

    @Override
    @Transactional
    public void delete(Long ownerId, Long companyId, Long itemId) {
        verifyCompanyOwnership(ownerId, companyId);
        stockItemRepository.delete(loadItem(companyId, itemId));
    }

    @Override
    public List<StockItemResponse> getLowStock(Long ownerId, Long companyId) {
        verifyCompanyOwnership(ownerId, companyId);
        return stockItemRepository.findLowStock(companyId).stream()
                .map(stockItemMapper::toResponse).toList();
    }

    // ---------- helpers ----------

    private StockGroup resolveGroup(Long companyId, Long stockGroupId) {
        if (stockGroupId == null) {
            return null;
        }
        return stockGroupRepository.findByIdAndCompanyId(stockGroupId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("StockGroup", "id", stockGroupId));
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private Company loadOwnedCompany(Long ownerId, Long companyId) {
        return companyRepository.findByIdAndOwnerId(companyId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));
    }

    private void verifyCompanyOwnership(Long ownerId, Long companyId) {
        if (companyRepository.findByIdAndOwnerId(companyId, ownerId).isEmpty()) {
            throw new ResourceNotFoundException("Company", "id", companyId);
        }
    }

    private StockItem loadItem(Long companyId, Long itemId) {
        return stockItemRepository.findByIdAndCompanyId(itemId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("StockItem", "id", itemId));
    }
}
