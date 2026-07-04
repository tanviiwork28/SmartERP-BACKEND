package com.smarterp.voucher.support;

import com.smarterp.voucher.entity.VoucherType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Generates per-type voucher numbers (PUR0001, SAL0001, ...) from a dedicated
 * PostgreSQL sequence per voucher type, giving atomic, concurrency-safe numbering.
 * Sequences are created lazily and idempotently.
 */
@Component
public class VoucherNumberGenerator {

    private final JdbcTemplate jdbcTemplate;
    private final Set<String> ensuredSequences = new HashSet<>();

    public VoucherNumberGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public synchronized String next(VoucherType type) {
        String sequence = type.getSequenceName();
        ensureSequenceExists(sequence);
        Long value = jdbcTemplate.queryForObject("SELECT nextval('" + sequence + "')", Long.class);
        return type.getPrefix() + String.format("%04d", value);
    }

    private void ensureSequenceExists(String sequence) {
        if (!ensuredSequences.contains(sequence)) {
            jdbcTemplate.execute(
                    "CREATE SEQUENCE IF NOT EXISTS " + sequence + " START WITH 1 INCREMENT BY 1");
            ensuredSequences.add(sequence);
        }
    }
}
