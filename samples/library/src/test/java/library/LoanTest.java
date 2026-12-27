package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoanTest {

    @Test
    void dueDateDependsOnMemberType() {
        assertEquals(Fixtures.DAY.plusDays(14), Fixtures.loan().due());
        assertEquals(Fixtures.DAY.plusDays(60),
                Loan.startingOn(Fixtures.DAY, Fixtures.teacher(), Fixtures.book()).due());
    }

    @Test
    void isNotLateOnTheDueDate() {
        assertFalse(Fixtures.loan().isOverdue(Fixtures.DAY.plusDays(14)));
        assertEquals(0, Fixtures.loan().daysLate(Fixtures.DAY.plusDays(14)));
    }

    @Test
    void countsLateDays() {
        assertTrue(Fixtures.loan().isOverdue(Fixtures.DAY.plusDays(17)));
        assertEquals(3, Fixtures.loan().daysLate(Fixtures.DAY.plusDays(17)));
    }
}
