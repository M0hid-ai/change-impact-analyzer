package impact.analysis;

import impact.model.DependencyGraph;
import impact.model.DependencyKind;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ImpactTraversalTest {

    private final DependencyGraph<String> graph = new DependencyGraph<>();

    @BeforeEach
    void buildCycleWithShortcut() {
        graph.addDependency("B", "A", DependencyKind.CALLS);
        graph.addDependency("C", "B", DependencyKind.CALLS);
        graph.addDependency("D", "C", DependencyKind.CALLS);
        graph.addDependency("D", "B", DependencyKind.CALLS);
        graph.addDependency("A", "D", DependencyKind.CALLS);
    }

    @Test
    void takesTheShortestPath() {
        ImpactTraversal<String> traversal = new ImpactTraversal<>(graph, List.of("A"), Integer.MAX_VALUE);
        assertEquals(2, traversal.distanceTo("D"));
        assertEquals(List.of("A", "B", "D"), traversal.pathTo("D"));
    }

    @Test
    void stopsInCycles() {
        assertEquals(Set.of("A", "B", "C", "D"),
                new ImpactTraversal<>(graph, List.of("A"), Integer.MAX_VALUE).reached());
    }

    @Test
    void respectsTheDistanceLimit() {
        assertEquals(Set.of("A", "B"), new ImpactTraversal<>(graph, List.of("A"), 1).reached());
    }
}
