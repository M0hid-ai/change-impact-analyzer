package impact.report;

import java.util.List;
import java.util.stream.Collectors;

/** The report formats the tool can produce. */
public final class ReportWriters {

    private static final List<ReportWriter> ALL =
            List.of(new TextReportWriter(), new CsvReportWriter(), new HtmlReportWriter());

    private ReportWriters() {
    }

    public static List<ReportWriter> all() {
        return ALL;
    }

    public static ReportWriter byFormat(String format) {
        return ALL.stream()
                .filter(writer -> writer.format().equalsIgnoreCase(format))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown format '" + format + "'. Choose one of: "
                        + ALL.stream().map(ReportWriter::format).collect(Collectors.joining(", "))));
    }
}
