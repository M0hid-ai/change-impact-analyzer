package impact.analysis;

import impact.model.ChangeTarget;
import impact.model.ImpactReport;
import impact.model.ProjectModel;

/** One way of predicting which types a change affects. */
public interface ImpactStrategy {

    /** Short identifier used on the command line. */
    String id();

    /** Name shown to people. */
    String displayName();

    ImpactReport analyze(ProjectModel project, ChangeTarget change);
}
