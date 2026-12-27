package impact.model;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Everything the analyser knows about a parsed Java project. */
public final class ProjectModel {

    private final Map<String, TypeInfo> types = new TreeMap<>();
    private final DependencyGraph<String> typeGraph;
    private final DependencyGraph<MemberId> memberGraph;
    private final List<String> warnings;

    public ProjectModel(Collection<TypeInfo> types,
                        DependencyGraph<String> typeGraph,
                        DependencyGraph<MemberId> memberGraph,
                        List<String> warnings) {
        types.forEach(type -> this.types.put(type.name(), type));
        this.typeGraph = typeGraph;
        this.memberGraph = memberGraph;
        this.warnings = List.copyOf(warnings);
    }

    public Collection<TypeInfo> types() {
        return Collections.unmodifiableCollection(types.values());
    }

    /** Finds a type by its full name, or by its simple name when that is unambiguous. */
    public Optional<TypeInfo> findType(String name) {
        TypeInfo exact = types.get(name);
        if (exact != null) {
            return Optional.of(exact);
        }
        List<TypeInfo> matches = types.values().stream()
                .filter(type -> type.simpleName().equals(name))
                .toList();
        return matches.size() == 1 ? Optional.of(matches.get(0)) : Optional.empty();
    }

    public DependencyGraph<String> typeGraph() {
        return typeGraph;
    }

    public DependencyGraph<MemberId> memberGraph() {
        return memberGraph;
    }

    /** Compiler messages for code that could not be fully resolved. */
    public List<String> warnings() {
        return warnings;
    }
}
