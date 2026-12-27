package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OverdueReportTest {

    private final LoanLedger ledger = new LoanLedger();
    private final OverdueReport report = new OverdueReport(ledger, new DailyFinePolicy(50, 1000));

    @Test
    void printsNameTitleAndFine() {
        ledger.record(Fixtures.loan());
        assertEquals("Sana | Clean Rooms | 1.00", report.print(Fixtures.DAY.plusDays(16)));
    }

    @Test
    void isEmptyWhenNothingIsLate() {
        ledger.record(Fixtures.loan());
        assertEquals("", report.print(Fixtures.DAY));
    }
}
