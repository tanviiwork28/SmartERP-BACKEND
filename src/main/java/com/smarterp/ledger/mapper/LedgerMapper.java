package com.smarterp.ledger.mapper;

import com.smarterp.ledger.dto.LedgerRequest;
import com.smarterp.ledger.dto.LedgerResponse;
import com.smarterp.ledger.entity.Ledger;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct mapper for Ledger. Server-managed fields are ignored so the client
 * can never set them via the request body.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LedgerMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ledgerCode", ignore = true)
    @Mapping(target = "currentBalance", ignore = true)
    @Mapping(target = "company", ignore = true)
    @Mapping(target = "active", ignore = true)
    Ledger toEntity(LedgerRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ledgerCode", ignore = true)
    @Mapping(target = "currentBalance", ignore = true)
    @Mapping(target = "company", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(LedgerRequest request, @MappingTarget Ledger ledger);

    @Mapping(target = "companyId", source = "company.id")
    @Mapping(target = "companyName", source = "company.companyName")
    LedgerResponse toResponse(Ledger ledger);
}
