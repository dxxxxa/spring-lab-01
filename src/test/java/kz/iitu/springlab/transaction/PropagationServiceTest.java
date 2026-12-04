
package kz.iitu.springlab.transaction;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PropagationServiceTest {

    @Autowired
    private PropagationService service;

    @Autowired
    private JdbcTemplate jdbc;

    private int count(String message) {
        return jdbc.queryForObject(
            "SELECT COUNT(*) FROM transaction_audit WHERE message = ?",
            Integer.class,
            message
        );
    }

    @Test
    void requiredRollback() {
        jdbc.update("DELETE FROM transaction_audit WHERE message = 'REQUIRED audit'");

        assertThrows(IllegalStateException.class,
            service::testRequired);

        assertEquals(0, count("REQUIRED audit"));

        System.out.println("REQUIRED: audit rolled back");
    }

    @Test
    void requiresNewCommit() {
        jdbc.update("DELETE FROM transaction_audit WHERE message = 'REQUIRES_NEW audit'");

        assertThrows(IllegalStateException.class,
            service::testRequiresNew);

        assertEquals(1, count("REQUIRES_NEW audit"));

        System.out.println("REQUIRES_NEW: audit survived rollback");
    }
}
