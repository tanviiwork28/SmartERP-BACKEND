package com.smarterp.ledger.controller;

import com.smarterp.common.dto.ApiResponse;
import com.smarterp.ledger.dto.LedgerRequest;
import com.smarterp.ledger.dto.LedgerResponse;
import com.smarterp.ledger.entity.LedgerType;
import com.smarterp.ledger.service.LedgerService;
import com.smarterp.security.UserPrincipal;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Ledger endpoints, nested under a company. The owning user is taken from the
 * JWT; {companyId} is validated against that owner on every call, so a user can
 * neither reach another user's company nor its ledgers.
 */
@RestController
@RequestMapping("/api/companies/{companyId}/ledgers")
@Tag(name = "Ledgers", description = "Chart of accounts / ledger management per company")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @PostMapping
    @Operation(summary = "Create a ledger (auto-generates ledgerCode; seeds currentBalance from openingBalance)")
    public ResponseEntity<ApiResponse<LedgerResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @Valid @RequestBody LedgerRequest request) {
        LedgerResponse created = ledgerService.create(principal.getId(), companyId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Ledger created", created));
    }

    @GetMapping
    @Operation(summary = "List all ledgers in the company")
    public ResponseEntity<ApiResponse<List<LedgerResponse>>> getAll(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(ledgerService.getAll(principal.getId(), companyId)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search ledgers by name (contains) and/or type")
    public ResponseEntity<ApiResponse<List<LedgerResponse>>> search(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @Parameter(description = "Case-insensitive partial ledger name")
            @RequestParam(required = false) String name,
            @Parameter(description = "Exact ledger type filter")
            @RequestParam(required = false) LedgerType type) {
        return ResponseEntity.ok(
                ApiResponse.success(ledgerService.search(principal.getId(), companyId, name, type)));
    }

    @GetMapping("/{ledgerId}")
    @Operation(summary = "Get a single ledger")
    public ResponseEntity<ApiResponse<LedgerResponse>> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long ledgerId) {
        return ResponseEntity.ok(
                ApiResponse.success(ledgerService.getById(principal.getId(), companyId, ledgerId)));
    }

    @PutMapping("/{ledgerId}")
    @Operation(summary = "Update a ledger (amending openingBalance adjusts currentBalance by the delta)")
    public ResponseEntity<ApiResponse<LedgerResponse>> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long ledgerId,
            @Valid @RequestBody LedgerRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Ledger updated",
                ledgerService.update(principal.getId(), companyId, ledgerId, request)));
    }

    @DeleteMapping("/{ledgerId}")
    @Operation(summary = "Delete a ledger (blocked if it has posted transactions)")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long ledgerId) {
        ledgerService.delete(principal.getId(), companyId, ledgerId);
        return ResponseEntity.ok(ApiResponse.success("Ledger deleted", null));
    }
}
