package bank;

/** Moves money between two accounts. */
public class TransferService {

    private final AuditLog log;

    public TransferService(AuditLog log) {
        this.log = log;
    }

    public void transfer(Account from, Account to, long cents) {
        from.withdraw(cents);
        to.deposit(cents);
        log.record(from.number() + " to " + to.number() + ": " + cents);
    }
}
