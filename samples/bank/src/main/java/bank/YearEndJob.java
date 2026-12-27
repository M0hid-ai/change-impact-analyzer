package bank;

import java.util.List;

/** Pays interest to all savings accounts. */
public class YearEndJob {

    private final AuditLog log;

    public YearEndJob(AuditLog log) {
        this.log = log;
    }

    public void run(List<SavingsAccount> accounts) {
        for (SavingsAccount account : accounts) {
            account.addYearlyInterest();
            log.record("Interest paid to " + account.number());
        }
    }
}
