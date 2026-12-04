
package kz.iitu.springlab.transaction;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OptimisticLockingTest {

    @Autowired EntityManagerFactory emf;
    @Autowired JdbcTemplate jdbc;

    @Test
    void staleUpdateMustFail() {

        jdbc.update(
            "UPDATE accounts SET balance = 1000, version = 0 WHERE id = 1"
        );

        EntityManager em1 = emf.createEntityManager();
        EntityManager em2 = emf.createEntityManager();

        try {
            em1.getTransaction().begin();
            em2.getTransaction().begin();

            Account first = em1.find(Account.class, 1L);
            Account second = em2.find(Account.class, 1L);

            first.debit(new BigDecimal("100.00"));
            em1.getTransaction().commit();

            second.debit(new BigDecimal("200.00"));

            assertThrows(RuntimeException.class, () ->
                em2.getTransaction().commit()
            );

            BigDecimal balance = jdbc.queryForObject(
                "SELECT balance FROM accounts WHERE id = 1",
                BigDecimal.class
            );

            Long version = jdbc.queryForObject(
                "SELECT version FROM accounts WHERE id = 1",
                Long.class
            );

            assertNotNull(balance);
            assertEquals(0, balance.compareTo(new BigDecimal("900.00")));
            assertEquals(1L, version);

            System.out.println(
                "OPTIMISTIC LOCK: stale update rejected"
            );
            System.out.println(
                "Balance=" + balance + ", version=" + version
            );

        } finally {
            if (em1.getTransaction().isActive())
                em1.getTransaction().rollback();

            if (em2.getTransaction().isActive())
                em2.getTransaction().rollback();

            em1.close();
            em2.close();
        }
    }
}
