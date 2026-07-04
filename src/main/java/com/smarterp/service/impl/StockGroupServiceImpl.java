package com.smarterp.inventory.service.impl;

import com.smarterp.company.entity.Company;
import com.smarterp.company.repository.CompanyRepository;
import com.smarterp.exception.DuplicateResourceException;
import com.smarterp.exception.ResourceNotFoundException;
import com.smarterp.inventory.dto.StockGroupRequest;
import com.smarterp.inventory.dto.StockGroupResponse;
import com.smarterp.inventory.entity.StockGroup;
import com.smarterp.inventory.mapper.StockGroupMapper;
import com.smarterp.inventory.repository.StockGroupRepository;
import com.smarterp.inventory.service.StockGroupService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StockGroupServiceImpl implements StockGroupService {

    private final StockGroupRepository stockGroupRepository;
    private final StockGroupMapper stockGroupMapper;
    private final CompanyRepository companyRepository;

    public StockGroupServiceImpl(StockGroupRepository stockGroupRepository,
                                 StockGroupMapper stockGroupMapper,
                                 CompanyRepository companyRepository) {
        this.stockGroupRepository = stockGroupRepository;
        this.stockGroupMapper = stockGroupMapper;
        this.companyRepository = companyRepository;
    }

    @Override
    @Transactional
    public StockGroupResponse create(Long ownerId, Long companyId, StockGroupRequest request) {
        Company company = loadOwnedCompany(ownerId, companyId);
        String name = request.groupName().trim();
        if (stockGroupRepository.existsByCompanyIdAndGroupNameIgnoreCase(companyId, name)) {
            throw new DuplicateResourceException("A stock group named '" + name + "' already exists");
        }
        StockGroup group = stockGroupMapper.toEntity(request);
        group.setGroupName(name);
        group.setCompany(company);
        return stockGroupMapper.toResponse(stockGroupRepository.save(group));
    }

    @Override
    public List<StockGroupResponse> getAll(Long ownerId, Long companyId) {
        verifyCompanyOwnership(ownerId, companyId);
        return stockGroupRepository.findByCompanyId(companyId).stream()
                .map(stockGroupMapper::toResponse).toList();
    }

    @Override
    public StockGroupResponse getById(Long ownerId, Long companyId, Long groupId) {
        verifyCompanyOwnership(ownerId, companyId);
        return stockGroupMapper.toResponse(loadGroup(companyId, groupId));
    }

    @Override
    @Transactional
    public StockGroupResponse update(Long ownerId, Long companyId, Long groupId, StockGroupRequest request) {
        verifyCompanyOwnership(ownerId, companyId);
        StockGroup group = loadGroup(companyId, groupId);
        String name = request.groupName().trim();
        if (stockGroupRepository.existsByCompanyIdAndGroupNameIgnoreCaseAndIdNot(companyId, name, groupId)) {
            throw new DuplicateResourceException("A stock group named '" + name + "' already exists");
        }
        stockGroupMapper.updateEntity(request, group);
        group.setGroupName(name);
        return stockGroupMapper.toResponse(group);
    }

    @Override
    @Transactional
    public void delete(Long ownerId, Long companyId, Long groupId) {
        verifyCompanyOwnership(ownerId, companyId);
        stockGroupRepository.delete(loadGroup(companyId, groupId));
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

    private StockGroup loadGroup(Long companyId, Long groupId) {
        return stockGroupRepository.findByIdAndCompanyId(groupId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("StockGroup", "id", groupId));
    }
}
