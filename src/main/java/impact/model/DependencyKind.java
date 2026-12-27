package impact.model;

/** The ways in which one piece of Java code can depend on another. */
public enum DependencyKind {
    EXTENDS("extends"),
    IMPLEMENTS("implements"),
    OVERRIDES("overrides"),
    INHERITS("inherits"),
    CALLS("calls"),
    DISPATCHES("may call at run time"),
    CREATES("creates"),
    USES_FIELD("uses field"),
    USES_TYPE("mentions type");

    private final String label;

    DependencyKind(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
