package com.smarterp.report.service;

import com.smarterp.report.dto.GstSummaryResponse;
import com.smarterp.report.dto.LedgerStatementResponse;
import com.smarterp.report.dto.StockSummaryResponse;
import com.smarterp.report.dto.TrialBalanceResponse;
import com.smarterp.report.dto.VoucherReportResponse;

/** Read-only reports, all scoped to (ownerId, companyId). */
public interface ReportService {

    TrialBalanceResponse trialBalance(Long ownerId, Long companyId);

    LedgerStatementResponse ledgerStatement(Long ownerId, Long companyId, Long ledgerId);

    StockSummaryResponse stockSummary(Long ownerId, Long companyId);

    VoucherReportResponse purchaseReport(Long ownerId, Long companyId);

    VoucherReportResponse salesReport(Long ownerId, Long companyId);

    GstSummaryResponse gstSummary(Long ownerId, Long companyId);
}
