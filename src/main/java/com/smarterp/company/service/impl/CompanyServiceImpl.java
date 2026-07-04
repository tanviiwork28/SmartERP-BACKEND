package com.smarterp.company.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.smarterp.company.dto.CompanyRequest;
import com.smarterp.company.dto.CompanyResponse;
import com.smarterp.company.entity.Company;
import com.smarterp.company.mapper.CompanyMapper;
import com.smarterp.company.repository.CompanyRepository;
import com.smarterp.company.service.CompanyService;
import com.smarterp.company.support.CompanyCodeGenerator;
import com.smarterp.exception.BadRequestException;
import com.smarterp.exception.CompanyLimitExceededException;
import com.smarterp.exception.DuplicateResourceException;
import com.smarterp.exception.ResourceNotFoundException;
import com.smarterp.user.entity.User;
import com.smarterp.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class CompanyServiceImpl implements CompanyService {

    /** Business rule: a user may own at most this many companies. */
    private static final int MAX_COMPANIES_PER_USER = 5;

    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;
    private final UserRepository userRepository;
    private final CompanyCodeGenerator companyCodeGenerator;

    public CompanyServiceImpl(CompanyRepository companyRepository,
                              CompanyMapper companyMapper,
                              UserRepository userRepository,
                              CompanyCodeGenerator companyCodeGenerator) {
        this.companyRepository = companyRepository;
        this.companyMapper = companyMapper;
        this.userRepository = userRepository;
        this.companyCodeGenerator = companyCodeGenerator;
    }

    @Override
    @Transactional
    public CompanyResponse create(Long ownerId, CompanyRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", ownerId));

        // Rule 2: maximum 5 companies per user
        long existing = companyRepository.countByOwnerId(ownerId);
        if (existing >= MAX_COMPANIES_PER_USER) {
            throw new CompanyLimitExceededException(
                    "Maximum of " + MAX_COMPANIES_PER_USER + " companies per user reached");
        }

        validateFinancialYear(request);

        String gst = normalizeUpper(request.gstNumber());
        String pan = normalizeUpper(request.panNumber());
        assertGstUniqueOnCreate(gst);
        assertPanUniqueOnCreate(pan);

        Company company = companyMapper.toEntity(request);
        company.setGstNumber(gst);
        company.setPanNumber(pan);
        company.setOwner(owner);
        company.setActive(true);
        company.setCompanyCode(companyCodeGenerator.next());

        Company saved = companyRepository.save(company);
        return companyMapper.toResponse(saved);
    }

    @Override
    public List<CompanyResponse> getAllForOwner(Long ownerId) {
        return companyRepository.findByOwnerId(ownerId).stream()
                .map(companyMapper::toResponse)
                .toList();
    }

    @Override
    public CompanyResponse getById(Long ownerId, Long companyId) {
        return companyMapper.toResponse(loadOwned(ownerId, companyId));
    }

    @Override
    @Transactional
    public CompanyResponse update(Long ownerId, Long companyId, CompanyRequest request) {
        Company company = loadOwned(ownerId, companyId);

        validateFinancialYear(request);

        String gst = normalizeUpper(request.gstNumber());
        String pan = normalizeUpper(request.panNumber());
        assertGstUniqueOnUpdate(gst, companyId);
        assertPanUniqueOnUpdate(pan, companyId);

        // MapStruct overwrites editable fields; code/owner/active/audit are preserved.
        companyMapper.updateEntity(request, company);
        company.setGstNumber(gst);
        company.setPanNumber(pan);

        return companyMapper.toResponse(company); // managed entity flushed on commit
    }

    @Override
    @Transactional
    public void delete(Long ownerId, Long companyId) {
        Company company = loadOwned(ownerId, companyId);
        companyRepository.delete(company);
    }

    @Override
    @Transactional
    public CompanyResponse activate(Long ownerId, Long companyId) {
        Company company = loadOwned(ownerId, companyId);
        company.setActive(true);
        return companyMapper.toResponse(company);
    }

    @Override
    @Transactional
    public CompanyResponse deactivate(Long ownerId, Long companyId) {
        Company company = loadOwned(ownerId, companyId);
        company.setActive(false);
        return companyMapper.toResponse(company);
    }

    // ---------- helpers ----------

    /** Loads a company that MUST belong to the given owner, else 404. */
    private Company loadOwned(Long ownerId, Long companyId) {
        return companyRepository.findByIdAndOwnerId(companyId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));
    }

    private void validateFinancialYear(CompanyRequest request) {
        if (!request.financialYearEnd().isAfter(request.financialYearStart())) {
            throw new BadRequestException("Financial year end must be after the start date");
        }
    }

    /** Trims and uppercases GST/PAN; returns null for blank so multiple NULLs are allowed. */
    private String normalizeUpper(String value) {
        return StringUtils.hasText(value) ? value.trim().toUpperCase() : null;
    }

    private void assertGstUniqueOnCreate(String gst) {
        if (gst != null && companyRepository.existsByGstNumberIgnoreCase(gst)) {
            throw new DuplicateResourceException("GST number already registered: " + gst);
        }
    }

    private void assertPanUniqueOnCreate(String pan) {
        if (pan != null && companyRepository.existsByPanNumberIgnoreCase(pan)) {
            throw new DuplicateResourceException("PAN number already registered: " + pan);
        }
    }

    private void assertGstUniqueOnUpdate(String gst, Long companyId) {
        if (gst != null && companyRepository.existsByGstNumberIgnoreCaseAndIdNot(gst, companyId)) {
            throw new DuplicateResourceException("GST number already registered: " + gst);
        }
    }

    private void assertPanUniqueOnUpdate(String pan, Long companyId) {
        if (pan != null && companyRepository.existsByPanNumberIgnoreCaseAndIdNot(pan, companyId)) {
            throw new DuplicateResourceException("PAN number already registered: " + pan);
        }
    }
}
