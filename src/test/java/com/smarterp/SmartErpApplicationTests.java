package com.smarterp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test: verifies the Spring context starts.
 * NOTE: @SpringBootTest loads the full context, so it requires a reachable
 * PostgreSQL database. To run only the pure unit tests without a DB, use:
 *   ./gradlew test --tests "*LedgerServiceImplTest"
 */
@SpringBootTest
class SmartErpApplicationTests {

    @Test
    void contextLoads() {
    }
}
