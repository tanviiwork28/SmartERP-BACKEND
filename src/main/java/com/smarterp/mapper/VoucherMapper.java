package com.smarterp.voucher.mapper;

import com.smarterp.voucher.dto.VoucherItemResponse;
import com.smarterp.voucher.dto.VoucherResponse;
import com.smarterp.voucher.entity.Voucher;
import com.smarterp.voucher.entity.VoucherItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper for voucher responses. Entity construction (with computed
 * amounts and generated number) is done in the service, so the mapper only
 * handles entity -> DTO.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VoucherMapper {

    @Mapping(target = "companyId", source = "company.id")
    VoucherResponse toResponse(Voucher voucher);

    VoucherItemResponse toItemResponse(VoucherItem item);

    List<VoucherItemResponse> toItemResponses(List<VoucherItem> items);
}
