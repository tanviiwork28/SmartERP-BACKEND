package com.smarterp.ledger.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.smarterp.company.entity.Company;
import com.smarterp.company.repository.CompanyRepository;
import com.smarterp.exception.DuplicateResourceException;
import com.smarterp.exception.ResourceInUseException;
import com.smarterp.exception.ResourceNotFoundException;
import com.smarterp.ledger.dto.LedgerRequest;
import com.smarterp.ledger.dto.LedgerResponse;
import com.smarterp.ledger.entity.Ledger;
import com.smarterp.ledger.entity.LedgerType;
import com.smarterp.ledger.mapper.LedgerMapper;
import com.smarterp.ledger.repository.LedgerRepository;
import com.smarterp.ledger.service.LedgerService;
import com.smarterp.ledger.support.LedgerCodeGenerator;
import com.smarterp.ledger.support.LedgerUsageChecker;

@Service
@Transactional(readOnly = true)
public class LedgerServiceImpl implements LedgerService {

    private final LedgerRepository ledgerRepository;
    private final LedgerMapper ledgerMapper;
    private final CompanyRepository companyRepository;
    private final LedgerCodeGenerator ledgerCodeGenerator;
    private final LedgerUsageChecker usageChecker;

    public LedgerServiceImpl(LedgerRepository ledgerRepository,
                             LedgerMapper ledgerMapper,
                             CompanyRepository companyRepository,
                             LedgerCodeGenerator ledgerCodeGenerator,
                             ObjectProvider<LedgerUsageChecker> usageCheckerProvider) {
        this.ledgerRepository = ledgerRepository;
        this.ledgerMapper = ledgerMapper;
        this.companyRepository = companyRepository;
        this.ledgerCodeGenerator = ledgerCodeGenerator;
        // Voucher module supplies the real implementation; until then "no transactions".
        this.usageChecker = usageCheckerProvider.getIfAvailable(() -> ledgerId -> false);
    }

    @Override
    @Transactional
    public LedgerResponse create(Long ownerId, Long companyId, LedgerRequest request) {
        Company company = loadOwnedCompany(ownerId, companyId);

        String name = request.ledgerName().trim();
        if (ledgerRepository.existsByCompanyIdAndLedgerNameIgnoreCase(companyId, name)) {
            throw new DuplicateResourceException(
                    "A ledger named '" + name + "' already exists in this company");
        }

        BigDecimal opening = request.openingBalance() != null ? request.openingBalance() : BigDecimal.ZERO;

        Ledger ledger = ledgerMapper.toEntity(request);
        ledger.setLedgerName(name);
        ledger.setCompany(company);
        ledger.setLedgerCode(ledgerCodeGenerator.next());
        ledger.setOpeningBalance(opening);
        ledger.setCurrentBalance(opening);   // Rule 4: opening initializes current
        ledger.setActive(true);

        Ledger saved = ledgerRepository.save(ledger);
        return ledgerMapper.toResponse(saved);
    }

    @Override
    public List<LedgerResponse> getAll(Long ownerId, Long companyId) {
        verifyCompanyOwnership(ownerId, companyId);
        return ledgerRepository.findByCompanyId(companyId).stream()
                .map(ledgerMapper::toResponse)
                .toList();
    }

    @Override
    public LedgerResponse getById(Long ownerId, Long companyId, Long ledgerId) {
        verifyCompanyOwnership(ownerId, companyId);
        return ledgerMapper.toResponse(loadLedger(companyId, ledgerId));
    }

    @Override
    @Transactional
    public LedgerResponse update(Long ownerId, Long companyId, Long ledgerId, LedgerRequest request) {
        verifyCompanyOwnership(ownerId, companyId);
        Ledger ledger = loadLedger(companyId, ledgerId);

        String name = request.ledgerName().trim();
        if (ledgerRepository.existsByCompanyIdAndLedgerNameIgnoreCaseAndIdNot(companyId, name, ledgerId)) {
            throw new DuplicateResourceException(
                    "A ledger named '" + name + "' already exists in this company");
        }

        // Keep currentBalance consistent if the opening balance is amended:
        // current = current + (newOpening - oldOpening), preserving any voucher movements.
        BigDecimal oldOpening = ledger.getOpeningBalance();
        BigDecimal newOpening = request.openingBalance() != null ? request.openingBalance() : BigDecimal.ZERO;

        ledgerMapper.updateEntity(request, ledger);      // sets name/type/description/openingBalance
        ledger.setLedgerName(name);
        ledger.setOpeningBalance(newOpening);
        ledger.setCurrentBalance(ledger.getCurrentBalance().add(newOpening.subtract(oldOpening)));

        return ledgerMapper.toResponse(ledger);          // dirty-checked, flushed on commit
    }

    @Override
    @Transactional
    public void delete(Long ownerId, Long companyId, Long ledgerId) {
        verifyCompanyOwnership(ownerId, companyId);
        Ledger ledger = loadLedger(companyId, ledgerId);

        // Rule 6: block deletion when transactions reference this ledger.
        if (usageChecker.hasTransactions(ledgerId)) {
            throw new ResourceInUseException(
                    "Ledger cannot be deleted because it has posted transactions");
        }
        ledgerRepository.delete(ledger);
    }

    @Override
    public List<LedgerResponse> search(Long ownerId, Long companyId, String name, LedgerType type) {
        verifyCompanyOwnership(ownerId, companyId);
        String normalizedName = StringUtils.hasText(name) ? name.trim() : null;
        return ledgerRepository.search(companyId, normalizedName, type).stream()
                .map(ledgerMapper::toResponse)
                .toList();
    }

    // ---------- helpers ----------

    /** Loads the company and asserts the caller owns it (Module 2 isolation), else 404. */
    private Company loadOwnedCompany(Long ownerId, Long companyId) {
        return companyRepository.findByIdAndOwnerId(companyId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));
    }

    private void verifyCompanyOwnership(Long ownerId, Long companyId) {
        if (!companyRepository.findByIdAndOwnerId(companyId, ownerId).isPresent()) {
            throw new ResourceNotFoundException("Company", "id", companyId);
        }
    }

    private Ledger loadLedger(Long companyId, Long ledgerId) {
        return ledgerRepository.findByIdAndCompanyId(ledgerId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Ledger", "id", ledgerId));
    }
}
