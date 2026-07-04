package com.smarterp.report.controller;

import com.smarterp.common.dto.ApiResponse;
import com.smarterp.report.dto.GstSummaryResponse;
import com.smarterp.report.dto.LedgerStatementResponse;
import com.smarterp.report.dto.StockSummaryResponse;
import com.smarterp.report.dto.TrialBalanceResponse;
import com.smarterp.report.dto.VoucherReportResponse;
import com.smarterp.report.service.ReportService;
import com.smarterp.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reporting endpoints, nested under a company so each report is automatically
 * scoped and ownership-checked (the spec's bare /reports/* paths can't carry the
 * required company context in a multi-company system).
 */
@RestController
@RequestMapping("/api/companies/{companyId}/reports")
@Tag(name = "Reports", description = "Trial balance, ledger statement, stock, purchase, sales and GST reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/trial-balance")
    @Operation(summary = "Trial balance: every ledger's debit/credit with totals")
    public ResponseEntity<ApiResponse<TrialBalanceResponse>> trialBalance(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(reportService.trialBalance(principal.getId(), companyId)));
    }

    @GetMapping("/ledger/{ledgerId}")
    @Operation(summary = "Ledger statement: all voucher entries affecting one ledger")
    public ResponseEntity<ApiResponse<LedgerStatementResponse>> ledgerStatement(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId,
            @PathVariable Long ledgerId) {
        return ResponseEntity.ok(
                ApiResponse.success(reportService.ledgerStatement(principal.getId(), companyId, ledgerId)));
    }

    @GetMapping("/stock-summary")
    @Operation(summary = "Stock summary: quantity and valuation per item, with total")
    public ResponseEntity<ApiResponse<StockSummaryResponse>> stockSummary(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(reportService.stockSummary(principal.getId(), companyId)));
    }

    @GetMapping("/purchases")
    @Operation(summary = "Purchase report: all PURCHASE vouchers with grand total")
    public ResponseEntity<ApiResponse<VoucherReportResponse>> purchases(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(reportService.purchaseReport(principal.getId(), companyId)));
    }

    @GetMapping("/sales")
    @Operation(summary = "Sales report: all SALES vouchers with grand total")
    public ResponseEntity<ApiResponse<VoucherReportResponse>> sales(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(reportService.salesReport(principal.getId(), companyId)));
    }

    @GetMapping("/gst-summary")
    @Operation(summary = "GST summary: taxable value and GST grouped by rate")
    public ResponseEntity<ApiResponse<GstSummaryResponse>> gstSummary(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(reportService.gstSummary(principal.getId(), companyId)));
    }
}
