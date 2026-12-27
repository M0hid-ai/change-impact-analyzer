import org.jacoco.core.analysis.Analyzer;
import org.jacoco.core.analysis.CoverageBuilder;
import org.jacoco.core.analysis.IBundleCoverage;
import org.jacoco.core.analysis.ICoverageNode;
import org.jacoco.core.analysis.IPackageCoverage;
import org.jacoco.core.tools.ExecFileLoader;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Turns JaCoCo execution data into a small CSV table. Usage: CoverageSummary data.exec classes output.csv */
public final class CoverageSummary {

    public static void main(String[] args) throws Exception {
        ExecFileLoader loader = new ExecFileLoader();
        loader.load(new File(args[0]));
        CoverageBuilder builder = new CoverageBuilder();
        new Analyzer(loader.getExecutionDataStore(), builder).analyzeAll(new File(args[1]));
        IBundleCoverage bundle = builder.getBundle("tool");
        StringBuilder csv = new StringBuilder("package,lines,covered_lines,line_coverage,branch_coverage\n");
        for (IPackageCoverage each : bundle.getPackages()) {
            csv.append(row(each.getName().replace('/', '.'), each));
        }
        csv.append(row("TOTAL", bundle));
        Files.writeString(Path.of(args[2]), csv);
        System.out.print(csv);
    }

    private static String row(String name, ICoverageNode node) {
        var lines = node.getLineCounter();
        var branches = node.getBranchCounter();
        return String.format(Locale.ROOT, "%s,%d,%d,%.1f%%,%s\n", name, lines.getTotalCount(), lines.getCoveredCount(),
                lines.getCoveredRatio() * 100,
                branches.getTotalCount() == 0 ? "n/a"
                        : String.format(Locale.ROOT, "%.1f%%", branches.getCoveredRatio() * 100));
    }
}
