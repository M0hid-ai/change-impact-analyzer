package impact.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Directed graph in which an edge {@code a -> b} means "a depends on b".
 * Edges are indexed in both directions because impact analysis walks them backwards.
 *
 * @param <N> node type
 */
public final class DependencyGraph<N extends Comparable<N>> {

    private final Map<N, Map<N, Set<DependencyKind>>> outgoing = new TreeMap<>();
    private final Map<N, Map<N, Set<DependencyKind>>> incoming = new TreeMap<>();

    public void addNode(N node) {
        outgoing.computeIfAbsent(node, n -> new TreeMap<>());
        incoming.computeIfAbsent(node, n -> new TreeMap<>());
    }

    /** Adds a dependency. Self-dependencies are ignored because they carry no impact. */
    public void addDependency(N from, N to, DependencyKind kind) {
        addNode(from);
        addNode(to);
        if (from.equals(to)) {
            return;
        }
        outgoing.get(from).computeIfAbsent(to, n -> EnumSet.noneOf(DependencyKind.class)).add(kind);
        incoming.get(to).computeIfAbsent(from, n -> EnumSet.noneOf(DependencyKind.class)).add(kind);
    }

    public boolean contains(N node) {
        return outgoing.containsKey(node);
    }

    public Set<N> nodes() {
        return Collections.unmodifiableSet(outgoing.keySet());
    }

    /** What the node itself relies on. */
    public Map<N, Set<DependencyKind>> dependenciesOf(N node) {
        return Collections.unmodifiableMap(outgoing.getOrDefault(node, Map.of()));
    }

    /** What relies on the node, and would therefore feel a change to it. */
    public Map<N, Set<DependencyKind>> dependentsOf(N node) {
        return Collections.unmodifiableMap(incoming.getOrDefault(node, Map.of()));
    }

    public int nodeCount() {
        return outgoing.size();
    }

    public int edgeCount() {
        return outgoing.values().stream().mapToInt(Map::size).sum();
    }
}
