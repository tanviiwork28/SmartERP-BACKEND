package com.smarterp.report.service.impl;

import com.smarterp.company.repository.CompanyRepository;
import com.smarterp.exception.ResourceNotFoundException;
import com.smarterp.ledger.entity.Ledger;
import com.smarterp.ledger.repository.LedgerRepository;
import com.smarterp.report.dto.GstSummaryResponse;
import com.smarterp.report.dto.GstSummaryRow;
import com.smarterp.report.dto.LedgerBalanceRow;
import com.smarterp.report.dto.LedgerStatementResponse;
import com.smarterp.report.dto.LedgerStatementRow;
import com.smarterp.report.dto.StockSummaryResponse;
import com.smarterp.report.dto.StockSummaryRow;
import com.smarterp.report.dto.TrialBalanceResponse;
import com.smarterp.report.dto.TrialBalanceRow;
import com.smarterp.report.dto.VoucherReportResponse;
import com.smarterp.report.dto.VoucherReportRow;
import com.smarterp.report.repository.ReportRepository;
import com.smarterp.report.service.ReportService;
import com.smarterp.voucher.entity.VoucherType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final CompanyRepository companyRepository;
    private final LedgerRepository ledgerRepository;

    public ReportServiceImpl(ReportRepository reportRepository,
                             CompanyRepository companyRepository,
                             LedgerRepository ledgerRepository) {
        this.reportRepository = reportRepository;
        this.companyRepository = companyRepository;
        this.ledgerRepository = ledgerRepository;
    }

    @Override
    public TrialBalanceResponse trialBalance(Long ownerId, Long companyId) {
        verifyCompanyOwnership(ownerId, companyId);

        List<LedgerBalanceRow> balances = reportRepository.findLedgerBalances(companyId);
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        List<TrialBalanceRow> rows = new java.util.ArrayList<>(balances.size());

        for (LedgerBalanceRow b : balances) {
            BigDecimal balance = b.balance() != null ? b.balance() : BigDecimal.ZERO;
            // Convention: positive balance -> debit column, negative -> credit column.
            BigDecimal debit = balance.signum() >= 0 ? balance : BigDecimal.ZERO;
            BigDecimal credit = balance.signum() < 0 ? balance.negate() : BigDecimal.ZERO;
            totalDebit = totalDebit.add(debit);
            totalCredit = totalCredit.add(credit);
            rows.add(TrialBalanceRow.builder()
                    .ledgerCode(b.ledgerCode())
                    .ledgerName(b.ledgerName())
                    .ledgerType(b.ledgerType())
                    .debit(debit)
                    .credit(credit)
                    .build());
        }
        return TrialBalanceResponse.builder()
                .rows(rows)
                .totalDebit(totalDebit)
                .totalCredit(totalCredit)
                .build();
    }

    @Override
    public LedgerStatementResponse ledgerStatement(Long ownerId, Long companyId, Long ledgerId) {
        verifyCompanyOwnership(ownerId, companyId);
        Ledger ledger = ledgerRepository.findByIdAndCompanyId(ledgerId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Ledger", "id", ledgerId));

        List<LedgerStatementRow> entries = reportRepository.findLedgerStatement(companyId, ledgerId);
        return LedgerStatementResponse.builder()
                .ledgerId(ledger.getId())
                .ledgerCode(ledger.getLedgerCode())
                .ledgerName(ledger.getLedgerName())
                .openingBalance(ledger.getOpeningBalance())
                .currentBalance(ledger.getCurrentBalance())
                .entries(entries)
                .build();
    }

    @Override
    public StockSummaryResponse stockSummary(Long ownerId, Long companyId) {
        verifyCompanyOwnership(ownerId, companyId);
        List<StockSummaryRow> rows = reportRepository.findStockSummary(companyId);
        BigDecimal totalValue = rows.stream()
                .map(r -> r.stockValue() != null ? r.stockValue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return StockSummaryResponse.builder().rows(rows).totalStockValue(totalValue).build();
    }

    @Override
    public VoucherReportResponse purchaseReport(Long ownerId, Long companyId) {
        return voucherReport(ownerId, companyId, VoucherType.PURCHASE);
    }

    @Override
    public VoucherReportResponse salesReport(Long ownerId, Long companyId) {
        return voucherReport(ownerId, companyId, VoucherType.SALES);
    }

    @Override
    public GstSummaryResponse gstSummary(Long ownerId, Long companyId) {
        verifyCompanyOwnership(ownerId, companyId);
        List<GstSummaryRow> rows = reportRepository.findGstSummary(companyId);
        BigDecimal totalTaxable = rows.stream()
                .map(r -> r.taxableValue() != null ? r.taxableValue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalGst = rows.stream()
                .map(r -> r.gstAmount() != null ? r.gstAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return GstSummaryResponse.builder()
                .rows(rows)
                .totalTaxableValue(totalTaxable)
                .totalGstAmount(totalGst)
                .build();
    }

    // ---------- helpers ----------

    private VoucherReportResponse voucherReport(Long ownerId, Long companyId, VoucherType type) {
        verifyCompanyOwnership(ownerId, companyId);
        List<VoucherReportRow> rows = reportRepository.findVoucherReport(companyId, type);
        BigDecimal grandTotal = rows.stream()
                .map(r -> r.totalAmount() != null ? r.totalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return VoucherReportResponse.builder()
                .voucherType(type)
                .rows(rows)
                .grandTotal(grandTotal)
                .build();
    }

    private void verifyCompanyOwnership(Long ownerId, Long companyId) {
        if (companyRepository.findByIdAndOwnerId(companyId, ownerId).isEmpty()) {
            throw new ResourceNotFoundException("Company", "id", companyId);
        }
    }
}
