package impact.analysis;

/** Follows type dependencies all the way: dependents, their dependents, and so on. */
public final class ClassChainStrategy extends TypeLevelStrategy {

    public ClassChainStrategy() {
        super(Integer.MAX_VALUE);
    }

    @Override
    public String id() {
        return "class";
    }

    @Override
    public String displayName() {
        return "Class chain";
    }
}
