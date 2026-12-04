package kz.iitu.springlab.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class TransferService {

    private final AccountRepository repository;

    public TransferService(AccountRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException(
                "Source and destination must differ"
            );
        }

        Account from = repository.findById(fromId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Source account not found"
                ));

        Account to = repository.findById(toId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Destination account not found"
                ));

        from.debit(amount);
        to.credit(amount);

        repository.save(from);
        repository.save(to);
    }

    @Transactional
    public void transferWithFailure(
            Long fromId, Long toId, BigDecimal amount) {

        Account from = repository.findById(fromId).orElseThrow();
        from.debit(amount);
        repository.saveAndFlush(from);

        throw new IllegalStateException(
            "Simulated failure after debit"
        );
    }

@Transactional
public void transferChecked(Long accountId, BigDecimal amount)
        throws Exception {

    Account account = repository.findById(accountId).orElseThrow();
    account.debit(amount);
    repository.saveAndFlush(account);

    throw new Exception("Checked exception without rollbackFor");
}

@Transactional(rollbackFor = Exception.class)
public void transferCheckedWithRollback(
        Long accountId, BigDecimal amount) throws Exception {

    Account account = repository.findById(accountId).orElseThrow();
    account.debit(amount);
    repository.saveAndFlush(account);

    throw new Exception("Checked exception with rollbackFor");
}

}