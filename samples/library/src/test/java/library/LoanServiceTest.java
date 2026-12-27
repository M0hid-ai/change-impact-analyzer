package library;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTest {

    private final CopyTracker copies = new CopyTracker();
    private final LoanLedger ledger = new LoanLedger();
    private final FineAccounts accounts = new FineAccounts();
    private final LoanService service =
            new LoanService(copies, ledger, accounts, new DailyFinePolicy(50, 1000));

    @BeforeEach
    void stockShelf() {
        copies.addCopies(Fixtures.isbn(), 3);
        copies.addCopies(Fixtures.otherIsbn(), 1);
    }

    @Test
    void lendingTakesACopy() {
        Loan loan = service.lend(Fixtures.student(), Fixtures.book(), Fixtures.DAY);
        assertEquals(Fixtures.DAY.plusDays(14), loan.due());
        assertEquals(2, copies.available(Fixtures.isbn()));
        assertEquals(1, ledger.openLoansOf(Fixtures.student()).size());
    }

    @Test
    void enforcesLoanLimit() {
        service.lend(Fixtures.student(), Fixtures.book(), Fixtures.DAY);
        service.lend(Fixtures.student(), Fixtures.otherBook(), Fixtures.DAY);
        LibraryException error = assertThrows(LibraryException.class,
                () -> service.lend(Fixtures.student(), Fixtures.book(), Fixtures.DAY));
        assertEquals("Loan limit reached", error.getMessage());
    }

    @Test
    void returningOnTimeIsFree() {
        service.lend(Fixtures.student(), Fixtures.book(), Fixtures.DAY);
        assertEquals(0, service.takeBack(Fixtures.student(), Fixtures.book(), Fixtures.DAY.plusDays(3)));
        assertEquals(3, copies.available(Fixtures.isbn()));
    }

    @Test
    void lateReturnBlocksNextLoan() {
        service.lend(Fixtures.student(), Fixtures.book(), Fixtures.DAY);
        assertEquals(100, service.takeBack(Fixtures.student(), Fixtures.book(), Fixtures.DAY.plusDays(16)));
        assertEquals(100, accounts.balanceOf(Fixtures.student()));
        assertThrows(LibraryException.class,
                () -> service.lend(Fixtures.student(), Fixtures.book(), Fixtures.DAY.plusDays(16)));
    }
}
