package com.smarterp.ledger;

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
import com.smarterp.ledger.service.impl.LedgerServiceImpl;
import com.smarterp.ledger.support.LedgerCodeGenerator;
import com.smarterp.ledger.support.LedgerUsageChecker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the ledger business rules: balance initialisation, code
 * generation, name uniqueness, company-ownership isolation, and delete guard.
 */
@ExtendWith(MockitoExtension.class)
class LedgerServiceImplTest {

    private static final Long OWNER_ID = 1L;
    private static final Long COMPANY_ID = 10L;
    private static final Long LEDGER_ID = 100L;

    @Mock private LedgerRepository ledgerRepository;
    @Mock private LedgerMapper ledgerMapper;
    @Mock private CompanyRepository companyRepository;
    @Mock private LedgerCodeGenerator ledgerCodeGenerator;
    @Mock private LedgerUsageChecker usageChecker;
    @Mock private ObjectProvider<LedgerUsageChecker> usageCheckerProvider;

    private LedgerServiceImpl service;

    @BeforeEach
    void setUp() {
        // The service resolves the usage checker from the provider in its constructor.
        when(usageCheckerProvider.getIfAvailable(any(Supplier.class))).thenReturn(usageChecker);
        service = new LedgerServiceImpl(
                ledgerRepository, ledgerMapper, companyRepository, ledgerCodeGenerator, usageCheckerProvider);
    }

    @Test
    void create_seedsCurrentBalanceFromOpening_andGeneratesCode() {
        Company company = new Company();
        company.setId(COMPANY_ID);
        when(companyRepository.findByIdAndOwnerId(COMPANY_ID, OWNER_ID)).thenReturn(Optional.of(company));
        when(ledgerRepository.existsByCompanyIdAndLedgerNameIgnoreCase(COMPANY_ID, "Cash")).thenReturn(false);
        when(ledgerMapper.toEntity(any(LedgerRequest.class))).thenReturn(new Ledger());
        when(ledgerCodeGenerator.next()).thenReturn("LED0001");
        when(ledgerRepository.save(any(Ledger.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ledgerMapper.toResponse(any(Ledger.class)))
                .thenReturn(LedgerResponse.builder().ledgerCode("LED0001").build());

        LedgerRequest request = new LedgerRequest("Cash", LedgerType.CASH, new BigDecimal("1000.00"), null);
        service.create(OWNER_ID, COMPANY_ID, request);

        ArgumentCaptor<Ledger> captor = ArgumentCaptor.forClass(Ledger.class);
        verify(ledgerRepository).save(captor.capture());
        Ledger saved = captor.getValue();

        assertEquals(new BigDecimal("1000.00"), saved.getOpeningBalance());
        assertEquals(new BigDecimal("1000.00"), saved.getCurrentBalance(), "current balance must equal opening");
        assertEquals("LED0001", saved.getLedgerCode());
        assertEquals(COMPANY_ID, saved.getCompany().getId());
        assertEquals("Cash", saved.getLedgerName());
    }

    @Test
    void create_duplicateNameInCompany_throwsDuplicate() {
        Company company = new Company();
        company.setId(COMPANY_ID);
        when(companyRepository.findByIdAndOwnerId(COMPANY_ID, OWNER_ID)).thenReturn(Optional.of(company));
        when(ledgerRepository.existsByCompanyIdAndLedgerNameIgnoreCase(COMPANY_ID, "Cash")).thenReturn(true);

        LedgerRequest request = new LedgerRequest("Cash", LedgerType.CASH, BigDecimal.ZERO, null);

        assertThrows(DuplicateResourceException.class,
                () -> service.create(OWNER_ID, COMPANY_ID, request));
        verify(ledgerRepository, never()).save(any());
    }

    @Test
    void create_companyNotOwnedByUser_throwsNotFound() {
        when(companyRepository.findByIdAndOwnerId(COMPANY_ID, OWNER_ID)).thenReturn(Optional.empty());

        LedgerRequest request = new LedgerRequest("Cash", LedgerType.CASH, BigDecimal.ZERO, null);

        assertThrows(ResourceNotFoundException.class,
                () -> service.create(OWNER_ID, COMPANY_ID, request));
        verify(ledgerRepository, never()).save(any());
    }

    @Test
    void delete_whenTransactionsExist_throwsInUse() {
        Company company = new Company();
        company.setId(COMPANY_ID);
        Ledger ledger = new Ledger();
        ledger.setId(LEDGER_ID);
        when(companyRepository.findByIdAndOwnerId(COMPANY_ID, OWNER_ID)).thenReturn(Optional.of(company));
        when(ledgerRepository.findByIdAndCompanyId(LEDGER_ID, COMPANY_ID)).thenReturn(Optional.of(ledger));
        when(usageChecker.hasTransactions(LEDGER_ID)).thenReturn(true);

        assertThrows(ResourceInUseException.class,
                () -> service.delete(OWNER_ID, COMPANY_ID, LEDGER_ID));
        verify(ledgerRepository, never()).delete(any());
    }

    @Test
    void delete_whenNoTransactions_deletesLedger() {
        Company company = new Company();
        company.setId(COMPANY_ID);
        Ledger ledger = new Ledger();
        ledger.setId(LEDGER_ID);
        when(companyRepository.findByIdAndOwnerId(COMPANY_ID, OWNER_ID)).thenReturn(Optional.of(company));
        when(ledgerRepository.findByIdAndCompanyId(LEDGER_ID, COMPANY_ID)).thenReturn(Optional.of(ledger));
        lenient().when(usageChecker.hasTransactions(LEDGER_ID)).thenReturn(false);

        service.delete(OWNER_ID, COMPANY_ID, LEDGER_ID);

        verify(ledgerRepository).delete(ledger);
    }
}
