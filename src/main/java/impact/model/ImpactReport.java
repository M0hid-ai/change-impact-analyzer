package impact.model;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** The answer to "if I change this, what else could break?". */
public record ImpactReport(ChangeTarget change, String strategy, List<ImpactedType> impacted, int totalTypes) {

    private static final Comparator<ImpactedType> NEAREST_FIRST =
            Comparator.comparingInt(ImpactedType::distance).thenComparing(ImpactedType::name);

    public ImpactReport {
        impacted = impacted.stream().sorted(NEAREST_FIRST).toList();
    }

    public Set<String> impactedNames() {
        Set<String> names = new TreeSet<>();
        impacted.forEach(type -> names.add(type.name()));
        return names;
    }

    public long countAt(RiskLevel level) {
        return impacted.stream().filter(type -> type.risk() == level).count();
    }

    /** Share of the other types in the project that may be affected, from 0 to 1. */
    public double impactRatio() {
        return totalTypes <= 1 ? 0 : (double) impacted.size() / (totalTypes - 1);
    }
}
