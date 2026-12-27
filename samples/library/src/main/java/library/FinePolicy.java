package library;

import java.time.LocalDate;

/** Decides what a late return costs, in cents. */
public interface FinePolicy {

    long fineFor(Loan loan, LocalDate returned);
}
