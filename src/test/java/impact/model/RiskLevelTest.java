package impact.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RiskLevelTest {

    @Test
    void fallsWithDistance() {
        assertEquals(RiskLevel.HIGH, RiskLevel.fromDistance(1));
        assertEquals(RiskLevel.MEDIUM, RiskLevel.fromDistance(2));
        assertEquals(RiskLevel.LOW, RiskLevel.fromDistance(3));
        assertEquals(RiskLevel.LOW, RiskLevel.fromDistance(9));
    }

    @Test
    void rejectsImpossibleDistance() {
        assertThrows(IllegalArgumentException.class, () -> RiskLevel.fromDistance(0));
    }
}
