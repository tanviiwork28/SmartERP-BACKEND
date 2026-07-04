package com.smarterp.voucher.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smarterp.company.entity.Company;
import com.smarterp.company.repository.CompanyRepository;
import com.smarterp.exception.BadRequestException;
import com.smarterp.exception.ResourceNotFoundException;
import com.smarterp.ledger.entity.Ledger;
import com.smarterp.ledger.repository.LedgerRepository;
import com.smarterp.voucher.dto.VoucherItemRequest;
import com.smarterp.voucher.dto.VoucherRequest;
import com.smarterp.voucher.dto.VoucherResponse;
import com.smarterp.voucher.entity.EntryType;
import com.smarterp.voucher.entity.Voucher;
import com.smarterp.voucher.entity.VoucherItem;
import com.smarterp.voucher.entity.VoucherStatus;
import com.smarterp.voucher.entity.VoucherType;
import com.smarterp.voucher.mapper.VoucherMapper;
import com.smarterp.voucher.repository.VoucherRepository;
import com.smarterp.voucher.service.VoucherService;
import com.smarterp.voucher.support.StockMovementHandler;
import com.smarterp.voucher.support.VoucherNumberGenerator;

@Service
@Transactional(readOnly = true)
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepository;
    private final VoucherMapper voucherMapper;
    private final CompanyRepository companyRepository;
    private final LedgerRepository ledgerRepository;
    private final VoucherNumberGenerator numberGenerator;
    private final StockMovementHandler stockMovementHandler;

    public VoucherServiceImpl(VoucherRepository voucherRepository,
                              VoucherMapper voucherMapper,
                              CompanyRepository companyRepository,
                              LedgerRepository ledgerRepository,
                              VoucherNumberGenerator numberGenerator,
                              ObjectProvider<StockMovementHandler> stockMovementHandlerProvider) {
        this.voucherRepository = voucherRepository;
        this.voucherMapper = voucherMapper;
        this.companyRepository = companyRepository;
        this.ledgerRepository = ledgerRepository;
        this.numberGenerator = numberGenerator;
        // Inventory module supplies the real handler; until then movements are a no-op.
        this.stockMovementHandler = stockMovementHandlerProvider.getIfAvailable(NoOpStockMovementHandler::new);
    }

    @Override
    @Transactional
    public VoucherResponse create(Long ownerId, Long companyId, VoucherRequest request) {
        Company company = loadOwnedCompany(ownerId, companyId);

        if (request.items() == null || request.items().isEmpty()) {
            throw new BadRequestException("A voucher must have at least one item");
        }

        Voucher voucher = new Voucher();
        voucher.setCompany(company);
        voucher.setVoucherType(request.voucherType());
        voucher.setVoucherDate(request.voucherDate());
        voucher.setReferenceNumber(request.referenceNumber());
        voucher.setNarration(request.narration());
        voucher.setStatus(VoucherStatus.POSTED);
        voucher.setVoucherNumber(numberGenerator.next(request.voucherType()));

        BigDecimal total = BigDecimal.ZERO;
        for (VoucherItemRequest line : request.items()) {
            // Every line's ledger must belong to this company.
            if (ledgerRepository.findByIdAndCompanyId(line.ledgerId(), companyId).isEmpty()) {
                throw new BadRequestException(
                        "Ledger " + line.ledgerId() + " does not belong to company " + companyId);
            }
            BigDecimal amount = resolveAmount(line);

            VoucherItem item = new VoucherItem();
            item.setLedgerId(line.ledgerId());
            item.setStockItemId(line.stockItemId());
            item.setQuantity(line.quantity());
            item.setRate(line.rate());
            item.setAmount(amount);
            item.setEntryType(line.entryType());
            voucher.addItem(item);

            total = total.add(amount);
        }
        voucher.setTotalAmount(total);          // Rule: total = sum(items)

        Voucher saved = voucherRepository.save(voucher);

        applyLedgerEffects(saved, false);       // PAY/REC/JRN move ledger balances
        applyStockEffects(saved, companyId, false); // PUR/SAL move inventory

        return voucherMapper.toResponse(saved);
    }

    @Override
    public List<VoucherResponse> getAll(Long ownerId, Long companyId, VoucherType type) {
        verifyCompanyOwnership(ownerId, companyId);
        List<Voucher> vouchers = (type == null)
                ? voucherRepository.findByCompanyIdOrderByVoucherDateDescIdDesc(companyId)
                : voucherRepository.findByCompanyIdAndVoucherTypeOrderByVoucherDateDescIdDesc(companyId, type);
        return vouchers.stream().map(voucherMapper::toResponse).toList();
    }

    @Override
    public VoucherResponse getById(Long ownerId, Long companyId, Long voucherId) {
        verifyCompanyOwnership(ownerId, companyId);
        return voucherMapper.toResponse(loadVoucher(companyId, voucherId));
    }

    @Override
    @Transactional
    public void delete(Long ownerId, Long companyId, Long voucherId) {
        verifyCompanyOwnership(ownerId, companyId);
        Voucher voucher = loadVoucher(companyId, voucherId);

        // Reverse the effects before removing, so balances and stock stay correct.
        applyLedgerEffects(voucher, true);
        applyStockEffects(voucher, companyId, true);

        voucherRepository.delete(voucher);
    }

    // ---------- effect application ----------

    /**
     * Moves ledger balances for PAYMENT/RECEIPT/JOURNAL vouchers.
     * Convention (documented simplification; refine when full double-entry dr/cr per line is modelled):
     *   RECEIPT  -> + amount   (funds received into the line ledger)
     *   PAYMENT  -> - amount   (funds paid out of the line ledger)
     *   JOURNAL  -> DEBIT +amount / CREDIT -amount (default DEBIT)
     *   PURCHASE / SALES -> no ledger effect here (they move stock instead)
     * When {@code reverse} is true the sign is flipped.
     */
    private void applyLedgerEffects(Voucher voucher, boolean reverse) {
        VoucherType type = voucher.getVoucherType();
        if (type == VoucherType.PURCHASE || type == VoucherType.SALES) {
            return;
        }
        int direction = reverse ? -1 : 1;
        for (VoucherItem item : voucher.getItems()) {
            BigDecimal signed = signedLedgerDelta(type, item).multiply(BigDecimal.valueOf(direction));
            Ledger ledger = ledgerRepository.findByIdAndCompanyId(item.getLedgerId(), voucher.getCompany().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ledger", "id", item.getLedgerId()));
            ledger.setCurrentBalance(ledger.getCurrentBalance().add(signed));
        }
    }

    private BigDecimal signedLedgerDelta(VoucherType type, VoucherItem item) {
        return switch (type) {
            case RECEIPT -> item.getAmount();
            case PAYMENT -> item.getAmount().negate();
            case JOURNAL -> item.getEntryType() == EntryType.CREDIT
                    ? item.getAmount().negate()
                    : item.getAmount();
            default -> BigDecimal.ZERO;
        };
    }

    /** Sends PURCHASE/SALES stock lines to the inventory handler (no-op until Phase 2). */
    private void applyStockEffects(Voucher voucher, Long companyId, boolean reverse) {
        VoucherType type = voucher.getVoucherType();
        if (type != VoucherType.PURCHASE && type != VoucherType.SALES) {
            return;
        }
        List<StockMovementHandler.StockLine> lines = new ArrayList<>();
        for (VoucherItem item : voucher.getItems()) {
            if (item.getStockItemId() != null && item.getQuantity() != null) {
                lines.add(new StockMovementHandler.StockLine(item.getStockItemId(), item.getQuantity()));
            }
        }
        if (lines.isEmpty()) {
            return;
        }
        if (reverse) {
            stockMovementHandler.reverseMovements(companyId, type, lines);
        } else {
            stockMovementHandler.applyMovements(companyId, type, lines);
        }
    }

    // ---------- helpers ----------

    private BigDecimal resolveAmount(VoucherItemRequest line) {
        if (line.quantity() != null && line.rate() != null) {
            return line.quantity().multiply(line.rate());
        }
        if (line.amount() != null) {
            return line.amount();
        }
        throw new BadRequestException(
                "Each line needs either an amount, or both quantity and rate (ledger " + line.ledgerId() + ")");
    }

    private Company loadOwnedCompany(Long ownerId, Long companyId) {
        return companyRepository.findByIdAndOwnerId(companyId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));
    }

    private void verifyCompanyOwnership(Long ownerId, Long companyId) {
        if (companyRepository.findByIdAndOwnerId(companyId, ownerId).isEmpty()) {
            throw new ResourceNotFoundException("Company", "id", companyId);
        }
    }

    private Voucher loadVoucher(Long companyId, Long voucherId) {
        return voucherRepository.findByIdAndCompanyId(voucherId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Voucher", "id", voucherId));
    }

    /** Fallback used until the inventory module registers a real handler bean. */
    static final class NoOpStockMovementHandler implements StockMovementHandler {
        @Override
        public void applyMovements(Long companyId, VoucherType type, List<StockLine> lines) {
            // no-op
        }

        @Override
        public void reverseMovements(Long companyId, VoucherType type, List<StockLine> lines) {
            // no-op
        }
    }
}
