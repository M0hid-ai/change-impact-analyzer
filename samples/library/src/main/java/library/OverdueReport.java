package library;

import java.time.LocalDate;
import java.util.stream.Collectors;

/** Lists overdue loans with the fine so far. */
public final class OverdueReport {

    private final LoanLedger ledger;
    private final FinePolicy policy;

    public OverdueReport(LoanLedger ledger, FinePolicy policy) {
        this.ledger = ledger;
        this.policy = policy;
    }

    public String print(LocalDate today) {
        return ledger.overdueOn(today).stream()
                .map(loan -> line(loan, today))
                .collect(Collectors.joining("\n"));
    }

    private String line(Loan loan, LocalDate today) {
        return loan.member().name() + " | " + loan.book().title() + " | "
                + MoneyFormat.format(policy.fineFor(loan, today));
    }
}
