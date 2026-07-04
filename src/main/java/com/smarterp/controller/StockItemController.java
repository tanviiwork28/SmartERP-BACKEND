package com.smarterp.inventory.controller;

import com.smarterp.common.dto.ApiResponse;
import com.smarterp.inventory.dto.StockItemRequest;
import com.smarterp.inventory.dto.StockItemResponse;
import com.smarterp.inventory.service.StockItemService;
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
@RequestMapping("/api/companies/{companyId}/stock-items")
@Tag(name = "Stock Items", description = "Inventory items (quantity moves via vouchers)")
public class StockItemController {

    private final StockItemService stockItemService;

    public StockItemController(StockItemService stockItemService) {
        this.stockItemService = stockItemService;
    }

    @PostMapping
    @Operation(summary = "Create a stock item (auto-generates itemCode; quantity = opening stock)")
    public ResponseEntity<ApiResponse<StockItemResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @Valid @RequestBody StockItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Stock item created",
                        stockItemService.create(principal.getId(), companyId, request)));
    }

    @GetMapping
    @Operation(summary = "List stock items")
    public ResponseEntity<ApiResponse<List<StockItemResponse>>> getAll(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(stockItemService.getAll(principal.getId(), companyId)));
    }

    @GetMapping("/low-stock")
    @Operation(summary = "List items at or below their reorder level (low-stock alert)")
    public ResponseEntity<ApiResponse<List<StockItemResponse>>> lowStock(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(stockItemService.getLowStock(principal.getId(), companyId)));
    }

    @GetMapping("/{itemId}")
    @Operation(summary = "Get a stock item")
    public ResponseEntity<ApiResponse<StockItemResponse>> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(ApiResponse.success(stockItemService.getById(principal.getId(), companyId, itemId)));
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "Update a stock item (quantity is not editable here)")
    public ResponseEntity<ApiResponse<StockItemResponse>> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long itemId,
            @Valid @RequestBody StockItemRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Stock item updated",
                stockItemService.update(principal.getId(), companyId, itemId, request)));
    }

    @DeleteMapping("/{itemId}")
    @Operation(summary = "Delete a stock item")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long itemId) {
        stockItemService.delete(principal.getId(), companyId, itemId);
        return ResponseEntity.ok(ApiResponse.success("Stock item deleted", null));
    }
}
