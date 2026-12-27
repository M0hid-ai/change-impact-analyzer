package library;

import java.time.LocalDate;

/** Reminds members about overdue books. */
public final class ReminderService {

    private final LoanLedger ledger;
    private final Notifier notifier;

    public ReminderService(LoanLedger ledger, Notifier notifier) {
        this.ledger = ledger;
        this.notifier = notifier;
    }

    public int remind(LocalDate today) {
        var overdue = ledger.overdueOn(today);
        for (Loan loan : overdue) {
            notifier.send(loan.member(), loan.book().title() + " is " + loan.daysLate(today) + " days late");
        }
        return overdue.size();
    }
}
