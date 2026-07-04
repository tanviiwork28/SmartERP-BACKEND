package com.smarterp.voucher.controller;

import com.smarterp.common.dto.ApiResponse;
import com.smarterp.security.UserPrincipal;
import com.smarterp.voucher.dto.VoucherRequest;
import com.smarterp.voucher.dto.VoucherResponse;
import com.smarterp.voucher.entity.VoucherType;
import com.smarterp.voucher.service.VoucherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Voucher endpoints, nested under a company. Owner is taken from the JWT and the
 * company is verified against that owner on every call.
 */
@RestController
@RequestMapping("/api/companies/{companyId}/vouchers")
@Tag(name = "Vouchers", description = "Purchase / Sales / Payment / Receipt / Journal vouchers")
public class VoucherController {

    private final VoucherService voucherService;

    public VoucherController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @PostMapping
    @Operation(summary = "Create & post a voucher (auto-numbers it and applies ledger/stock effects)")
    public ResponseEntity<ApiResponse<VoucherResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @Valid @RequestBody VoucherRequest request) {
        VoucherResponse created = voucherService.create(principal.getId(), companyId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Voucher created", created));
    }

    @GetMapping
    @Operation(summary = "List vouchers in a company, optionally filtered by type")
    public ResponseEntity<ApiResponse<List<VoucherResponse>>> getAll(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @Parameter(description = "Optional voucher type filter")
            @RequestParam(required = false) VoucherType type) {
        return ResponseEntity.ok(ApiResponse.success(voucherService.getAll(principal.getId(), companyId, type)));
    }

    @GetMapping("/{voucherId}")
    @Operation(summary = "Get a single voucher with its line items")
    public ResponseEntity<ApiResponse<VoucherResponse>> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long voucherId) {
        return ResponseEntity.ok(
                ApiResponse.success(voucherService.getById(principal.getId(), companyId, voucherId)));
    }

    @DeleteMapping("/{voucherId}")
    @Operation(summary = "Delete a voucher (reverses its ledger/stock effects first)")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long voucherId) {
        voucherService.delete(principal.getId(), companyId, voucherId);
        return ResponseEntity.ok(ApiResponse.success("Voucher deleted", null));
    }
}
