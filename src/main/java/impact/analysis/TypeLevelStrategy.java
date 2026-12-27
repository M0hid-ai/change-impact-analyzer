package impact.analysis;

import impact.model.ChangeTarget;
import impact.model.ImpactReport;
import impact.model.ImpactedType;
import impact.model.ProjectModel;

import java.util.List;

/** Shared behaviour of strategies that treat a whole type as the unit of change. */
abstract class TypeLevelStrategy implements ImpactStrategy {

    private final int maxDistance;

    TypeLevelStrategy(int maxDistance) {
        this.maxDistance = maxDistance;
    }

    @Override
    public ImpactReport analyze(ProjectModel project, ChangeTarget change) {
        if (!project.typeGraph().contains(change.type())) {
            throw new IllegalArgumentException("Unknown type: " + change.type());
        }
        ImpactTraversal<String> traversal =
                new ImpactTraversal<>(project.typeGraph(), List.of(change.type()), maxDistance);
        List<ImpactedType> impacted = traversal.reached().stream()
                .filter(type -> !type.equals(change.type()))
                .map(type -> new ImpactedType(type, traversal.distanceTo(type), traversal.pathTo(type)))
                .toList();
        return new ImpactReport(change, displayName(), impacted, project.types().size());
    }
}
