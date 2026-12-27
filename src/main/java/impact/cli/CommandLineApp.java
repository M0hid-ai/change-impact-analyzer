package impact.cli;

import impact.analysis.ChangeTargetResolver;
import impact.analysis.Strategies;
import impact.model.ImpactReport;
import impact.model.MemberId;
import impact.model.ProjectModel;
import impact.model.TypeInfo;
import impact.parser.ProjectParseException;
import impact.parser.ProjectParser;
import impact.report.ReportWriters;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Text interface to the analyser. Returns exit codes instead of ending the process, so it can be tested. */
public final class CommandLineApp {

    public static final int OK = 0;
    public static final int FAILED = 1;
    public static final int BAD_USAGE = 2;

    private static final Set<String> OPTIONS = Set.of("--change", "--strategy", "--format", "--out");
    private static final String USAGE = """
            Usage:
              list <project folder>
              analyze <project folder> --change <Type | Type#member> [options]

            Options for analyze:
              --strategy direct|class|method   how to follow dependencies (default: method)
              --format   txt|csv|html          report format (default: txt)
              --out      <file>                write the report to a file

            Run without arguments to open the desktop app.
            """;

    private final PrintStream out;
    private final PrintStream err;

    public CommandLineApp(PrintStream out, PrintStream err) {
        this.out = out;
        this.err = err;
    }

    public int run(String... args) {
        try {
            if (args.length < 2) {
                throw new IllegalArgumentException("A command and a project folder are needed.");
            }
            Path project = Path.of(args[1]);
            Map<String, String> options = readOptions(List.of(args).subList(2, args.length));
            switch (args[0]) {
                case "list" -> list(parse(project));
                case "analyze" -> analyze(project, options);
                default -> throw new IllegalArgumentException("Unknown command '" + args[0] + "'.");
            }
            return OK;
        } catch (IllegalArgumentException e) {
            err.println(e.getMessage());
            err.println();
            err.print(USAGE);
            return BAD_USAGE;
        } catch (ProjectParseException | IOException e) {
            err.println(e.getMessage());
            return FAILED;
        }
    }

    private static Map<String, String> readOptions(List<String> args) {
        Map<String, String> options = new HashMap<>();
        for (int i = 0; i < args.size(); i += 2) {
            String name = args.get(i);
            if (!OPTIONS.contains(name)) {
                throw new IllegalArgumentException("Unknown option '" + name + "'.");
            }
            if (i + 1 == args.size()) {
                throw new IllegalArgumentException("Option " + name + " needs a value.");
            }
            options.put(name, args.get(i + 1));
        }
        return options;
    }

    private ProjectModel parse(Path folder) throws ProjectParseException {
        ProjectModel project = new ProjectParser().parse(folder);
        if (!project.warnings().isEmpty()) {
            err.println("Warning: " + project.warnings().size()
                    + " compile error(s) in the project, so some dependencies may be missing.");
        }
        return project;
    }

    private void list(ProjectModel project) {
        for (TypeInfo type : project.types()) {
            out.println(type.name() + " (" + type.form() + ", " + type.lines() + " lines)");
            for (MemberId member : type.members()) {
                out.println("  " + member.signature());
            }
        }
    }

    private void analyze(Path folder, Map<String, String> options) throws ProjectParseException, IOException {
        if (!options.containsKey("--change")) {
            throw new IllegalArgumentException("Option --change is required.");
        }
        var strategy = Strategies.byId(options.getOrDefault("--strategy", "method"));
        var writer = ReportWriters.byFormat(options.getOrDefault("--format", "txt"));
        ProjectModel project = parse(folder);
        ImpactReport report = strategy.analyze(project,
                new ChangeTargetResolver().resolve(project, options.get("--change")));
        String text = writer.write(report);
        if (options.containsKey("--out")) {
            Path file = Path.of(options.get("--out"));
            Files.writeString(file, text);
            out.println("Report written to " + file);
        } else {
            out.print(text);
        }
    }
}
