package library;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReminderServiceTest {

    @Test
    void remindsOnlyAboutOverdueLoans() {
        LoanLedger ledger = new LoanLedger();
        MessageLog log = new MessageLog();
        ReminderService service = new ReminderService(ledger, log);
        ledger.record(Fixtures.loan());
        assertEquals(0, service.remind(Fixtures.DAY));
        assertEquals(1, service.remind(Fixtures.DAY.plusDays(16)));
        assertEquals(List.of("Sana: Clean Rooms is 2 days late"), log.messages());
    }
}
