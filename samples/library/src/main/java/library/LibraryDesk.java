package library;

import java.time.LocalDate;
import java.util.List;

/** The front desk: one entry point for the whole library. */
public final class LibraryDesk {

    private final Catalog catalog = new Catalog();
    private final CopyTracker copies = new CopyTracker();
    private final MemberRegistry members = new MemberRegistry();
    private final LoanLedger ledger = new LoanLedger();
    private final FineAccounts accounts = new FineAccounts();
    private final SearchService search = new SearchService(catalog);
    private final LoanService loans;
    private final ReservationService reservations;

    public LibraryDesk(FinePolicy policy, Notifier notifier) {
        this.loans = new LoanService(copies, ledger, accounts, policy);
        this.reservations = new ReservationService(copies, new ReservationQueue(), notifier);
    }

    public void addBook(Book book, int count) {
        catalog.add(book);
        copies.addCopies(book.isbn(), count);
    }

    public void join(Member member) {
        members.register(member);
    }

    public LocalDate borrow(String memberId, Isbn isbn, LocalDate today) {
        return loans.lend(members.find(memberId), catalog.find(isbn), today).due();
    }

    public String giveBack(String memberId, Isbn isbn, LocalDate today) {
        Book book = catalog.find(isbn);
        long fine = loans.takeBack(members.find(memberId), book, today);
        reservations.bookReturned(book);
        return fine == 0 ? "No fine" : "Fine: " + MoneyFormat.format(fine);
    }

    public int reserve(String memberId, Isbn isbn) {
        return reservations.reserve(members.find(memberId), catalog.find(isbn));
    }

    public void payFine(String memberId, long cents) {
        accounts.pay(members.find(memberId), cents);
    }

    public List<String> find(String text) {
        return search.search(text).stream().map(Book::describe).toList();
    }
}
