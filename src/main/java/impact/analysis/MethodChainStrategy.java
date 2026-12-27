package impact.analysis;

import impact.model.ChangeTarget;
import impact.model.ImpactReport;
import impact.model.ImpactedType;
import impact.model.MemberId;
import impact.model.ProjectModel;
import impact.model.TypeInfo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Follows dependencies between individual methods and fields, including calls that
 * reach an overriding method at run time, then reports the types that own them.
 */
public final class MethodChainStrategy implements ImpactStrategy {

    @Override
    public String id() {
        return "method";
    }

    @Override
    public String displayName() {
        return "Method chain";
    }

    @Override
    public ImpactReport analyze(ProjectModel project, ChangeTarget change) {
        TypeInfo type = project.findType(change.type())
                .orElseThrow(() -> new IllegalArgumentException("Unknown type: " + change.type()));
        List<MemberId> changed = change.member().map(List::of).orElse(type.members());
        for (MemberId member : changed) {
            if (!project.memberGraph().contains(member)) {
                throw new IllegalArgumentException("Unknown member: " + member);
            }
        }
        ImpactTraversal<MemberId> traversal =
                new ImpactTraversal<>(project.memberGraph(), changed, Integer.MAX_VALUE);
        Map<String, ImpactedType> impacted = new LinkedHashMap<>();
        if (change.member().isEmpty()) {
            // Replacing a whole type also touches code that only mentions its name.
            project.typeGraph().dependentsOf(type.name()).keySet().forEach(dependent ->
                    impacted.put(dependent, new ImpactedType(dependent, 1, List.of(type.name(), dependent))));
        }
        for (MemberId member : traversal.reached()) {
            if (!member.type().equals(type.name())) {
                // Members arrive nearest first, so the first one seen gives the shortest path.
                impacted.putIfAbsent(member.type(), new ImpactedType(member.type(), traversal.distanceTo(member),
                        traversal.pathTo(member).stream().map(MemberId::toString).toList()));
            }
        }
        return new ImpactReport(change, displayName(), List.copyOf(impacted.values()), project.types().size());
    }
}
