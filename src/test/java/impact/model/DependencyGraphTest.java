package impact.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DependencyGraphTest {

    private final DependencyGraph<String> graph = new DependencyGraph<>();

    @Test
    void canBeReadInBothDirections() {
        graph.addDependency("Cart", "Price", DependencyKind.CALLS);
        assertEquals(Set.of("Price"), graph.dependenciesOf("Cart").keySet());
        assertEquals(Set.of("Cart"), graph.dependentsOf("Price").keySet());
        assertTrue(graph.dependentsOf("Cart").isEmpty());
    }

    @Test
    void mergesKindsOnOneEdge() {
        graph.addDependency("Cart", "Price", DependencyKind.CALLS);
        graph.addDependency("Cart", "Price", DependencyKind.CREATES);
        assertEquals(1, graph.edgeCount());
        assertEquals(Set.of(DependencyKind.CALLS, DependencyKind.CREATES), graph.dependentsOf("Price").get("Cart"));
    }

    @Test
    void ignoresSelfDependencies() {
        graph.addDependency("Cart", "Cart", DependencyKind.CALLS);
        assertEquals(1, graph.nodeCount());
        assertEquals(0, graph.edgeCount());
    }

    @Test
    void knowsItsNodes() {
        graph.addNode("Label");
        assertTrue(graph.contains("Label"));
        assertFalse(graph.contains("Other"));
        assertEquals(Set.of("Label"), graph.nodes());
        assertTrue(graph.dependentsOf("Other").isEmpty());
    }
}
