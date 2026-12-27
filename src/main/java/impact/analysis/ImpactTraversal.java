package impact.analysis;

import impact.model.DependencyGraph;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Breadth-first walk from the changed nodes to everything that depends on them.
 * Breadth-first order guarantees that the recorded distance and path are the shortest.
 */
final class ImpactTraversal<N extends Comparable<N>> {

    private record Step<N>(int distance, N previous) {
    }

    private final Map<N, Step<N>> visited = new LinkedHashMap<>();

    ImpactTraversal(DependencyGraph<N> graph, Collection<N> changed, int maxDistance) {
        Deque<N> queue = new ArrayDeque<>();
        for (N node : changed) {
            visited.put(node, new Step<>(0, null));
            queue.add(node);
        }
        while (!queue.isEmpty()) {
            N node = queue.remove();
            int distance = visited.get(node).distance() + 1;
            if (distance > maxDistance) {
                break;
            }
            for (N dependent : graph.dependentsOf(node).keySet()) {
                if (visited.putIfAbsent(dependent, new Step<>(distance, node)) == null) {
                    queue.add(dependent);
                }
            }
        }
    }

    /** Reached nodes in order of increasing distance, starting with the changed nodes. */
    Set<N> reached() {
        return visited.keySet();
    }

    int distanceTo(N node) {
        return visited.get(node).distance();
    }

    List<N> pathTo(N node) {
        LinkedList<N> path = new LinkedList<>();
        for (N current = node; current != null; current = visited.get(current).previous()) {
            path.addFirst(current);
        }
        return path;
    }
}
