package impact.analysis;

import java.util.List;
import java.util.stream.Collectors;

/** The strategies the tool offers, from simplest to most detailed. */
public final class Strategies {

    private static final List<ImpactStrategy> ALL =
            List.of(new DirectImpactStrategy(), new ClassChainStrategy(), new MethodChainStrategy());

    private Strategies() {
    }

    public static List<ImpactStrategy> all() {
        return ALL;
    }

    public static ImpactStrategy byId(String id) {
        return ALL.stream()
                .filter(strategy -> strategy.id().equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown strategy '" + id + "'. Choose one of: "
                        + ALL.stream().map(ImpactStrategy::id).collect(Collectors.joining(", "))));
    }
}
