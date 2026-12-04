
package kz.iitu.springlab.transaction;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class IsolationTest {

    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;

    private double read(Connection c) throws Exception {
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                 "SELECT balance FROM accounts WHERE id = 1")) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    private void experiment(int isolation, boolean changes)
            throws Exception {

        jdbc.update(
            "UPDATE accounts SET balance = 1000 WHERE id = 1"
        );

        try (Connection c1 = dataSource.getConnection();
             Connection c2 = dataSource.getConnection()) {

            c1.setTransactionIsolation(isolation);
            c1.setAutoCommit(false);
            c2.setAutoCommit(false);

            try {
                double first = read(c1);

                try (Statement s = c2.createStatement()) {
                    s.executeUpdate(
                        "UPDATE accounts SET balance = 900 WHERE id = 1"
                    );
                }
                c2.commit();

                double second = read(c1);

                System.out.println(
                    "Isolation " + isolation +
                    ": first=" + first +
                    ", second=" + second
                );

                assertEquals(1000.0, first);

                if (changes) {
                    assertEquals(900.0, second);
                } else {
                    assertEquals(1000.0, second);
                }
            } finally {
                c1.rollback();
            }
        }
    }

    @Test
    void readCommitted() throws Exception {
        experiment(Connection.TRANSACTION_READ_COMMITTED, true);
    }

    @Test
    void repeatableRead() throws Exception {
        experiment(Connection.TRANSACTION_REPEATABLE_READ, false);
    }
}
