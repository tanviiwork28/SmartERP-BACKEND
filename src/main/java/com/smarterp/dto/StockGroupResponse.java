package com.smarterp.inventory.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record StockGroupResponse(
        Long id,
        String groupName,
        String description,
        Long companyId,
        Instant createdAt,
        Instant updatedAt
) {
}
