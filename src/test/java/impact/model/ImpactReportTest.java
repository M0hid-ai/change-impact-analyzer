package impact.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ImpactReportTest {

    private final ImpactReport report = new ImpactReport(ChangeTarget.ofType("Price"), "Test", List.of(
            new ImpactedType("Shop", 2, List.of("Price", "Cart", "Shop")),
            new ImpactedType("Cart", 1, List.of("Price", "Cart"))), 5);

    @Test
    void listsNearestFirst() {
        assertEquals(List.of("Cart", "Shop"), report.impacted().stream().map(ImpactedType::name).toList());
        assertEquals(Set.of("Cart", "Shop"), report.impactedNames());
    }

    @Test
    void countsByRisk() {
        assertEquals(1, report.countAt(RiskLevel.HIGH));
        assertEquals(1, report.countAt(RiskLevel.MEDIUM));
        assertEquals(0, report.countAt(RiskLevel.LOW));
    }

    @Test
    void ratioLeavesOutTheChangedType() {
        assertEquals(0.5, report.impactRatio());
        assertEquals(0, new ImpactReport(ChangeTarget.ofType("Price"), "Test", List.of(), 1).impactRatio());
    }
}
