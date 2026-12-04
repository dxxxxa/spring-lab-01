
package kz.iitu.springlab.transaction;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final JdbcTemplate jdbc;

    public AuditService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void saveRequired(String message) {
        save(message);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveRequiresNew(String message) {
        save(message);
    }

    private void save(String message) {
        jdbc.update(
            "INSERT INTO transaction_audit(message) VALUES (?)",
            message
        );
    }
}
