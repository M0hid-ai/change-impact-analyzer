package impact.report;

import impact.model.ImpactReport;
import impact.model.ImpactedType;

/** Comma-separated values for spreadsheets. */
public final class CsvReportWriter implements ReportWriter {

    @Override
    public String format() {
        return "csv";
    }

    @Override
    public String toString() {
        return "CSV spreadsheet";
    }

    @Override
    public String write(ImpactReport report) {
        StringBuilder csv = new StringBuilder("type,risk,distance,path\n");
        for (ImpactedType type : report.impacted()) {
            csv.append(quote(type.name())).append(',')
                    .append(type.risk()).append(',')
                    .append(type.distance()).append(',')
                    .append(quote(String.join(" -> ", type.path()))).append('\n');
        }
        return csv.toString();
    }

    private static String quote(String value) {
        return value.contains(",") || value.contains("\"") ? '"' + value.replace("\"", "\"\"") + '"' : value;
    }
}
