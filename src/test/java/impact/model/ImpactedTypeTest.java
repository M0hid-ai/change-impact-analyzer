package impact.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImpactedTypeTest {

    @Test
    void derivesRiskFromDistance() {
        assertEquals(RiskLevel.MEDIUM, new ImpactedType("Shop", 2, List.of("Price", "Cart", "Shop")).risk());
    }
}
