package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GraceFinePolicyTest {

    private final GraceFinePolicy policy = new GraceFinePolicy(50, 1000, 2);

    @Test
    void forgivesTheFirstDays() {
        assertEquals(0, policy.fineFor(Fixtures.loan(), Fixtures.DAY.plusDays(16)));
    }

    @Test
    void chargesAfterTheGracePeriod() {
        assertEquals(50, policy.fineFor(Fixtures.loan(), Fixtures.DAY.plusDays(17)));
    }

    @Test
    void keepsTheMaximum() {
        assertEquals(1000, policy.fineFor(Fixtures.loan(), Fixtures.DAY.plusDays(200)));
    }
}
