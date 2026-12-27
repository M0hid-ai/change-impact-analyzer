package library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Loans that have not been returned yet. */
public final class LoanLedger {

    private final List<Loan> open = new ArrayList<>();

    public void record(Loan loan) {
        open.add(loan);
    }

    public Loan close(Member member, Isbn isbn) {
        for (Loan loan : openLoansOf(member)) {
            if (loan.book().isbn().equals(isbn)) {
                open.remove(loan);
                return loan;
            }
        }
        throw new LibraryException(member.name() + " did not borrow this book");
    }

    public List<Loan> openLoansOf(Member member) {
        return open.stream().filter(loan -> loan.member().id().equals(member.id())).toList();
    }

    public List<Loan> overdueOn(LocalDate today) {
        return open.stream().filter(loan -> loan.isOverdue(today)).toList();
    }
}
