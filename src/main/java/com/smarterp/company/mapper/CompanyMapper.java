package com.smarterp.company.mapper;

import com.smarterp.company.dto.CompanyRequest;
import com.smarterp.company.dto.CompanyResponse;
import com.smarterp.company.entity.Company;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct mapper for Company. unmappedTargetPolicy = IGNORE keeps the build
 * clean for server-managed fields (id, companyCode, owner, active, audit) that
 * intentionally aren't sourced from the request.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CompanyMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "companyCode", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "active", ignore = true)
    Company toEntity(CompanyRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "companyCode", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(CompanyRequest request, @MappingTarget Company company);

    @Mapping(target = "ownerId", source = "owner.id")
    @Mapping(target = "ownerName", source = "owner.fullName")
    CompanyResponse toResponse(Company company);
}
