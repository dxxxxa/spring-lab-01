
package kz.iitu.springlab.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TransferServiceTest {

    @Autowired
    private TransferService service;

    @Autowired
    private AccountRepository repository;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void resetBalances() {
        jdbc.update("UPDATE accounts SET balance = 1000, version = 0 WHERE id = 1");
        jdbc.update("UPDATE accounts SET balance = 500, version = 0 WHERE id = 2");
    }

    private void assertBalance(long id, String expected) {
        assertEquals(
            0,
            repository.findById(id).orElseThrow()
                .getBalance().compareTo(new BigDecimal(expected))
        );
    }

    @Test
    void successfulTransfer() {
        service.transfer(1L, 2L, new BigDecimal("100.00"));

        assertBalance(1L, "900.00");
        assertBalance(2L, "600.00");

        System.out.println("SUCCESS: Alice=900, Bob=600");
    }

    @Test
    void insufficientFunds() {
        assertThrows(IllegalStateException.class, () ->
            service.transfer(1L, 2L, new BigDecimal("2000.00"))
        );

        assertBalance(1L, "1000.00");
        assertBalance(2L, "500.00");

        System.out.println("SUCCESS: Insufficient funds rejected");
    }

    @Test
    void rollbackAfterFailure() {
        assertThrows(IllegalStateException.class, () ->
            service.transferWithFailure(
                1L, 2L, new BigDecimal("100.00"))
        );

        assertBalance(1L, "1000.00");
        assertBalance(2L, "500.00");

        System.out.println("SUCCESS: Transaction rolled back");
    }
}
