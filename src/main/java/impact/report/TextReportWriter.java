package impact.report;

import impact.model.ImpactReport;
import impact.model.ImpactedType;
import impact.model.RiskLevel;

import java.util.Locale;

/** Plain text for the terminal. */
public final class TextReportWriter implements ReportWriter {

    @Override
    public String format() {
        return "txt";
    }

    @Override
    public String toString() {
        return "Plain text";
    }

    @Override
    public String write(ImpactReport report) {
        StringBuilder text = new StringBuilder();
        text.append("Change:   ").append(report.change().describe()).append('\n');
        text.append("Strategy: ").append(report.strategy()).append('\n');
        text.append(String.format(Locale.ROOT, "Impacted: %d of %d other types (%.0f%%)%n",
                report.impacted().size(), Math.max(0, report.totalTypes() - 1), report.impactRatio() * 100));
        for (RiskLevel level : RiskLevel.values()) {
            if (report.countAt(level) == 0) {
                continue;
            }
            text.append('\n').append(level).append(" risk\n");
            for (ImpactedType type : report.impacted()) {
                if (type.risk() == level) {
                    text.append("  ").append(type.name()).append('\n');
                    text.append("      ").append(String.join(" -> ", type.path())).append('\n');
                }
            }
        }
        return text.toString().replace("\r\n", "\n");
    }
}
