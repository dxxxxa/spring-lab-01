
package kz.iitu.springlab.transaction;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CheckedExceptionTest {

    @Autowired TransferService service;
    @Autowired JdbcTemplate jdbc;

    private BigDecimal balance() {
        return jdbc.queryForObject(
            "SELECT balance FROM accounts WHERE id = 1",
            BigDecimal.class
        );
    }

    private void reset() {
        jdbc.update(
            "UPDATE accounts SET balance = 1000, version = 0 WHERE id = 1"
        );
    }

    @Test
    void checkedExceptionWithoutRollback() {
        reset();

        assertThrows(Exception.class, () ->
            service.transferChecked(1L, new BigDecimal("100"))
        );

        assertEquals(0,
            balance().compareTo(new BigDecimal("900")));

        System.out.println("CHECKED: transaction committed");
    }

    @Test
    void checkedExceptionWithRollbackFor() {
        reset();

        assertThrows(Exception.class, () ->
            service.transferCheckedWithRollback(
                1L, new BigDecimal("100"))
        );

        assertEquals(0,
            balance().compareTo(new BigDecimal("1000")));

        System.out.println("ROLLBACK_FOR: transaction rolled back");
    }
}
