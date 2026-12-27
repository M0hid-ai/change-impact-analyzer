package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoanLedgerTest {

    private final LoanLedger ledger = new LoanLedger();

    @Test
    void listsOpenLoansOfOneMember() {
        ledger.record(Fixtures.loan());
        assertEquals(1, ledger.openLoansOf(Fixtures.student()).size());
        assertEquals(0, ledger.openLoansOf(Fixtures.teacher()).size());
    }

    @Test
    void closesLoan() {
        ledger.record(Fixtures.loan());
        assertEquals("Clean Rooms", ledger.close(Fixtures.student(), Fixtures.isbn()).book().title());
        assertTrue(ledger.openLoansOf(Fixtures.student()).isEmpty());
    }

    @Test
    void cannotCloseLoanThatWasNeverMade() {
        assertThrows(LibraryException.class, () -> ledger.close(Fixtures.student(), Fixtures.isbn()));
    }

    @Test
    void listsOverdueLoans() {
        ledger.record(Fixtures.loan());
        assertEquals(0, ledger.overdueOn(Fixtures.DAY.plusDays(14)).size());
        assertEquals(1, ledger.overdueOn(Fixtures.DAY.plusDays(15)).size());
    }
}
