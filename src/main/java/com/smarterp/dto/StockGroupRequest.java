package com.smarterp.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StockGroupRequest(

        @NotBlank(message = "Group name is required")
        @Size(max = 120, message = "Group name must be at most 120 characters")
        String groupName,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description
) {
}
