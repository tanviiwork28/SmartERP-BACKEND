package com.smarterp.voucher.repository;

import com.smarterp.voucher.entity.Voucher;
import com.smarterp.voucher.entity.VoucherType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Company-scoped data access for {@link Voucher}. */
public interface VoucherRepository extends JpaRepository<Voucher, Long> {

    List<Voucher> findByCompanyIdOrderByVoucherDateDescIdDesc(Long companyId);

    List<Voucher> findByCompanyIdAndVoucherTypeOrderByVoucherDateDescIdDesc(Long companyId, VoucherType type);

    Optional<Voucher> findByIdAndCompanyId(Long id, Long companyId);
}
