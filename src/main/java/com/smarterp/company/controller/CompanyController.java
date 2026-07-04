package com.smarterp.company.controller;

import com.smarterp.common.dto.ApiResponse;
import com.smarterp.company.dto.CompanyRequest;
import com.smarterp.company.dto.CompanyResponse;
import com.smarterp.company.service.CompanyService;
import com.smarterp.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Company management endpoints. Every operation is implicitly scoped to the
 * authenticated user (the owner), resolved from the JWT principal — clients
 * never pass an ownerId, so one user can never reach another's companies.
 */
@RestController
@RequestMapping("/api/companies")
@Tag(name = "Companies", description = "Multi-company management (max 5 per user)")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PostMapping
    @Operation(summary = "Create a company (auto-generates companyCode; enforces the 5-company limit)")
    public ResponseEntity<ApiResponse<CompanyResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CompanyRequest request) {
        CompanyResponse created = companyService.create(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Company created", created));
    }

    @GetMapping
    @Operation(summary = "List the authenticated user's companies")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getAll(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(companyService.getAllForOwner(principal.getId())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one company owned by the user")
    public ResponseEntity<ApiResponse<CompanyResponse>> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(companyService.getById(principal.getId(), id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a company")
    public ResponseEntity<ApiResponse<CompanyResponse>> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Company updated",
                companyService.update(principal.getId(), id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Permanently delete a company")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        companyService.delete(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Company deleted", null));
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activate a company")
    public ResponseEntity<ApiResponse<CompanyResponse>> activate(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Company activated",
                companyService.activate(principal.getId(), id)));
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate a company")
    public ResponseEntity<ApiResponse<CompanyResponse>> deactivate(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Company deactivated",
                companyService.deactivate(principal.getId(), id)));
    }
}
