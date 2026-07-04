package com.smarterp.ledger.support;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Generates unique, sequential ledger codes (LED0001, LED0002, ...) using a
 * dedicated PostgreSQL sequence for atomic, concurrency-safe allocation.
 * The sequence is created lazily and idempotently.
 */
@Component
public class LedgerCodeGenerator {

    private static final String PREFIX = "LED";
    private static final String SEQUENCE_NAME = "ledger_code_seq";

    private final JdbcTemplate jdbcTemplate;
    private volatile boolean sequenceEnsured = false;

    public LedgerCodeGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public synchronized String next() {
        ensureSequenceExists();
        Long value = jdbcTemplate.queryForObject(
                "SELECT nextval('" + SEQUENCE_NAME + "')", Long.class);
        return PREFIX + String.format("%04d", value);
    }

    private void ensureSequenceExists() {
        if (!sequenceEnsured) {
            jdbcTemplate.execute(
                    "CREATE SEQUENCE IF NOT EXISTS " + SEQUENCE_NAME + " START WITH 1 INCREMENT BY 1");
            sequenceEnsured = true;
        }
    }
}
