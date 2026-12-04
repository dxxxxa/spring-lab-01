
package kz.iitu.springlab.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PropagationService {

    private final AuditService audit;

    public PropagationService(AuditService audit) {
        this.audit = audit;
    }

    @Transactional
    public void testRequired() {
        audit.saveRequired("REQUIRED audit");

        throw new IllegalStateException(
            "Outer transaction failed"
        );
    }

    @Transactional
    public void testRequiresNew() {
        audit.saveRequiresNew("REQUIRES_NEW audit");

        throw new IllegalStateException(
            "Outer transaction failed"
        );
    }
}
