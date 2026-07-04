package com.smarterp.inventory.mapper;

import com.smarterp.inventory.dto.StockGroupRequest;
import com.smarterp.inventory.dto.StockGroupResponse;
import com.smarterp.inventory.entity.StockGroup;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StockGroupMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "company", ignore = true)
    StockGroup toEntity(StockGroupRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "company", ignore = true)
    void updateEntity(StockGroupRequest request, @MappingTarget StockGroup group);

    @Mapping(target = "companyId", source = "company.id")
    StockGroupResponse toResponse(StockGroup group);
}
