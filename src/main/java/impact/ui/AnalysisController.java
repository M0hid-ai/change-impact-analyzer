package impact.ui;

import impact.analysis.ImpactStrategy;
import impact.model.ChangeTarget;
import impact.model.ImpactReport;
import impact.model.ProjectModel;
import impact.parser.ProjectParseException;
import impact.parser.ProjectParser;
import impact.report.ReportWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/** Holds the state behind the window and talks to the analysis layer. Contains no Swing code. */
public final class AnalysisController {

    private final ProjectParser parser = new ProjectParser();
    private ProjectModel project;
    private ImpactReport report;

    public synchronized ProjectModel open(Path folder) throws ProjectParseException {
        ProjectModel opened = parser.parse(folder);
        project = opened;
        report = null;
        return opened;
    }

    public synchronized ImpactReport analyze(ChangeTarget change, ImpactStrategy strategy) {
        if (project == null) {
            throw new IllegalStateException("Open a project first.");
        }
        report = strategy.analyze(project, change);
        return report;
    }

    public synchronized Optional<ImpactReport> lastReport() {
        return Optional.ofNullable(report);
    }

    public synchronized void export(Path file, ReportWriter writer) throws IOException {
        if (report == null) {
            throw new IllegalStateException("Run an analysis first.");
        }
        Files.writeString(file, writer.write(report));
    }
}
