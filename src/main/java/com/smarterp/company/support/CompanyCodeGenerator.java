package com.smarterp.company.support;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Generates unique, sequential company codes (CMP0001, CMP0002, ...).
 *
 * Backed by a dedicated PostgreSQL sequence so generation is atomic and
 * concurrency-safe even across multiple application instances — a simple
 * "SELECT MAX(code)+1" approach would race under load. The sequence is created
 * lazily and idempotently with CREATE SEQUENCE IF NOT EXISTS, so it works
 * regardless of Hibernate's ddl-auto setting.
 */
@Component
public class CompanyCodeGenerator {

    private static final String PREFIX = "CMP";
    private static final String SEQUENCE_NAME = "company_code_seq";

    private final JdbcTemplate jdbcTemplate;
    private volatile boolean sequenceEnsured = false;

    public CompanyCodeGenerator(JdbcTemplate jdbcTemplate) {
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
