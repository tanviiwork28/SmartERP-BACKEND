package com.smarterp.inventory.support;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Generates unique, sequential stock-item codes (ITM0001, ITM0002, ...) from a
 * dedicated PostgreSQL sequence. Created lazily and idempotently.
 */
@Component
public class ItemCodeGenerator {

    private static final String PREFIX = "ITM";
    private static final String SEQUENCE_NAME = "stock_item_code_seq";

    private final JdbcTemplate jdbcTemplate;
    private volatile boolean sequenceEnsured = false;

    public ItemCodeGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public synchronized String next() {
        ensureSequenceExists();
        Long value = jdbcTemplate.queryForObject("SELECT nextval('" + SEQUENCE_NAME + "')", Long.class);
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
