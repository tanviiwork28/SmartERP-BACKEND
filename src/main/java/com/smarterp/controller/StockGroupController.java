package com.smarterp.inventory.controller;

import com.smarterp.common.dto.ApiResponse;
import com.smarterp.inventory.dto.StockGroupRequest;
import com.smarterp.inventory.dto.StockGroupResponse;
import com.smarterp.inventory.service.StockGroupService;
import com.smarterp.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/companies/{companyId}/stock-groups")
@Tag(name = "Stock Groups", description = "Inventory item categories per company")
public class StockGroupController {

    private final StockGroupService stockGroupService;

    public StockGroupController(StockGroupService stockGroupService) {
        this.stockGroupService = stockGroupService;
    }

    @PostMapping
    @Operation(summary = "Create a stock group")
    public ResponseEntity<ApiResponse<StockGroupResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @Valid @RequestBody StockGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Stock group created",
                        stockGroupService.create(principal.getId(), companyId, request)));
    }

    @GetMapping
    @Operation(summary = "List stock groups")
    public ResponseEntity<ApiResponse<List<StockGroupResponse>>> getAll(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(stockGroupService.getAll(principal.getId(), companyId)));
    }

    @GetMapping("/{groupId}")
    @Operation(summary = "Get a stock group")
    public ResponseEntity<ApiResponse<StockGroupResponse>> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long groupId) {
        return ResponseEntity.ok(ApiResponse.success(stockGroupService.getById(principal.getId(), companyId, groupId)));
    }

    @PutMapping("/{groupId}")
    @Operation(summary = "Update a stock group")
    public ResponseEntity<ApiResponse<StockGroupResponse>> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long groupId,
            @Valid @RequestBody StockGroupRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Stock group updated",
                stockGroupService.update(principal.getId(), companyId, groupId, request)));
    }

    @DeleteMapping("/{groupId}")
    @Operation(summary = "Delete a stock group")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long groupId) {
        stockGroupService.delete(principal.getId(), companyId, groupId);
        return ResponseEntity.ok(ApiResponse.success("Stock group deleted", null));
    }
}
