package impact.analysis;

/** Baseline: only types that refer to the changed type directly. */
public final class DirectImpactStrategy extends TypeLevelStrategy {

    public DirectImpactStrategy() {
        super(1);
    }

    @Override
    public String id() {
        return "direct";
    }

    @Override
    public String displayName() {
        return "Direct dependents";
    }
}
