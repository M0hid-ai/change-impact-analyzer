package impact.report;

import impact.model.ChangeTarget;
import impact.model.ImpactReport;
import impact.model.ImpactedType;

import java.util.List;

/** A small report shared by the writer tests. */
final class Reports {

    private Reports() {
    }

    static ImpactReport sample() {
        return new ImpactReport(ChangeTarget.ofType("Price"), "Class chain", List.of(
                new ImpactedType("Cart", 1, List.of("Price", "Cart")),
                new ImpactedType("Shop", 2, List.of("Price", "Cart#add(Price,int)", "Shop"))), 5);
    }
}
