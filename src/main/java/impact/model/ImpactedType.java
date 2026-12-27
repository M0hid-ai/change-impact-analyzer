package impact.model;

import java.util.List;

/**
 * One type that the change may affect.
 *
 * @param name     fully qualified type name
 * @param distance number of dependency steps from the change
 * @param path     the chain of nodes that carries the change here, starting at the change
 */
public record ImpactedType(String name, int distance, List<String> path) {

    public ImpactedType {
        path = List.copyOf(path);
    }

    public RiskLevel risk() {
        return RiskLevel.fromDistance(distance);
    }
}
