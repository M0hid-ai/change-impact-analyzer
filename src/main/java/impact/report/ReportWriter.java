package impact.report;

import impact.model.ImpactReport;

/** Turns an impact report into text in one particular format. */
public interface ReportWriter {

    /** Format name, which is also the file extension. */
    String format();

    String write(ImpactReport report);
}
