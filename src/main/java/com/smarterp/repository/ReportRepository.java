package com.smarterp.report.repository;

import com.smarterp.report.dto.GstSummaryRow;
import com.smarterp.report.dto.LedgerBalanceRow;
import com.smarterp.report.dto.LedgerStatementRow;
import com.smarterp.report.dto.StockSummaryRow;
import com.smarterp.report.dto.VoucherReportRow;
import com.smarterp.voucher.entity.VoucherType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Read-only reporting queries. Every query uses a JPQL constructor expression so
 * the database returns exactly the projected DTO columns — no entities are
 * loaded and nothing is fetched that the report doesn't need.
 */
@Repository
public class ReportRepository {

    @PersistenceContext
    private EntityManager em;

    /** Ledger balances for the trial balance (debit/credit split is done in the service). */
    public List<LedgerBalanceRow> findLedgerBalances(Long companyId) {
        return em.createQuery("""
                        SELECT new com.smarterp.report.dto.LedgerBalanceRow(
                            l.ledgerCode, l.ledgerName, l.ledgerType, l.currentBalance)
                        FROM Ledger l
                        WHERE l.company.id = :companyId
                        ORDER BY l.ledgerCode
                        """, LedgerBalanceRow.class)
                .setParameter("companyId", companyId)
                .getResultList();
    }

    /** All voucher lines that touch a given ledger, newest first. */
    public List<LedgerStatementRow> findLedgerStatement(Long companyId, Long ledgerId) {
        return em.createQuery("""
                        SELECT new com.smarterp.report.dto.LedgerStatementRow(
                            v.voucherDate, v.voucherNumber, v.voucherType, v.narration, i.amount)
                        FROM VoucherItem i
                        JOIN i.voucher v
                        WHERE v.company.id = :companyId
                          AND i.ledgerId = :ledgerId
                        ORDER BY v.voucherDate DESC, v.id DESC
                        """, LedgerStatementRow.class)
                .setParameter("companyId", companyId)
                .setParameter("ledgerId", ledgerId)
                .getResultList();
    }

    /** Per-item stock summary with valuation (quantity * purchasePrice). */
    public List<StockSummaryRow> findStockSummary(Long companyId) {
        return em.createQuery("""
                        SELECT new com.smarterp.report.dto.StockSummaryRow(
                            s.itemCode, s.itemName, s.quantity, s.reorderLevel,
                            s.quantity * s.purchasePrice)
                        FROM StockItem s
                        WHERE s.company.id = :companyId
                        ORDER BY s.itemName
                        """, StockSummaryRow.class)
                .setParameter("companyId", companyId)
                .getResultList();
    }

    /** Voucher header rows for a single type (used by purchase & sales reports). */
    public List<VoucherReportRow> findVoucherReport(Long companyId, VoucherType type) {
        return em.createQuery("""
                        SELECT new com.smarterp.report.dto.VoucherReportRow(
                            v.voucherNumber, v.voucherDate, v.referenceNumber, v.totalAmount)
                        FROM Voucher v
                        WHERE v.company.id = :companyId
                          AND v.voucherType = :type
                        ORDER BY v.voucherDate DESC, v.id DESC
                        """, VoucherReportRow.class)
                .setParameter("companyId", companyId)
                .setParameter("type", type)
                .getResultList();
    }

    /** GST snapshot grouped by tax rate across stock items. */
    public List<GstSummaryRow> findGstSummary(Long companyId) {
        return em.createQuery("""
                        SELECT new com.smarterp.report.dto.GstSummaryRow(
                            s.gstRate,
                            COUNT(s),
                            SUM(s.quantity * s.sellingPrice),
                            SUM(s.quantity * s.sellingPrice * s.gstRate / 100))
                        FROM StockItem s
                        WHERE s.company.id = :companyId
                        GROUP BY s.gstRate
                        ORDER BY s.gstRate
                        """, GstSummaryRow.class)
                .setParameter("companyId", companyId)
                .getResultList();
    }
}
