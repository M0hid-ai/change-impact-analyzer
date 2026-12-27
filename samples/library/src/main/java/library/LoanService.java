package library;

import java.time.LocalDate;

/** Lends books and takes them back. */
public final class LoanService {

    private final CopyTracker copies;
    private final LoanLedger ledger;
    private final FineAccounts accounts;
    private final FinePolicy policy;

    public LoanService(CopyTracker copies, LoanLedger ledger, FineAccounts accounts, FinePolicy policy) {
        this.copies = copies;
        this.ledger = ledger;
        this.accounts = accounts;
        this.policy = policy;
    }

    public Loan lend(Member member, Book book, LocalDate today) {
        if (!accounts.isClear(member)) {
            throw new LibraryException("Unpaid fines");
        }
        if (!member.mayBorrowAnother(ledger.openLoansOf(member).size())) {
            throw new LibraryException("Loan limit reached");
        }
        copies.take(book.isbn());
        Loan loan = Loan.startingOn(today, member, book);
        ledger.record(loan);
        return loan;
    }

    public long takeBack(Member member, Book book, LocalDate today) {
        Loan loan = ledger.close(member, book.isbn());
        copies.putBack(book.isbn());
        long fine = policy.fineFor(loan, today);
        accounts.charge(member, fine);
        return fine;
    }
}
