package com.smarterp.inventory.mapper;

import com.smarterp.inventory.dto.StockItemResponse;
import com.smarterp.inventory.entity.StockItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Maps StockItem -> response. Entity creation/update is done in the service
 * (it controls itemCode, company, group resolution and quantity), so the mapper
 * only produces the response, computing the lowStock flag inline.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StockItemMapper {

    @Mapping(target = "companyId", source = "company.id")
    @Mapping(target = "stockGroupId", source = "stockGroup.id")
    @Mapping(target = "stockGroupName", source = "stockGroup.groupName")
    @Mapping(target = "lowStock",
            expression = "java(item.getQuantity().compareTo(item.getReorderLevel()) <= 0)")
    StockItemResponse toResponse(StockItem item);
}
