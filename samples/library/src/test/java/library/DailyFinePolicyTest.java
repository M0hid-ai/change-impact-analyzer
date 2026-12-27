package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DailyFinePolicyTest {

    private final DailyFinePolicy policy = new DailyFinePolicy(50, 1000);

    @Test
    void chargesPerLateDay() {
        assertEquals(150, policy.fineFor(Fixtures.loan(), Fixtures.DAY.plusDays(17)));
    }

    @Test
    void stopsAtTheMaximum() {
        assertEquals(1000, policy.maximum());
        assertEquals(1000, policy.fineFor(Fixtures.loan(), Fixtures.DAY.plusDays(200)));
    }

    @Test
    void isFreeWhenOnTime() {
        assertEquals(0, policy.fineFor(Fixtures.loan(), Fixtures.DAY));
    }
}
