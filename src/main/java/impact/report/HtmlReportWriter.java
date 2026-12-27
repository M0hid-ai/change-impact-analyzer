package impact.report;

import impact.model.ImpactReport;
import impact.model.ImpactedType;

import java.util.Locale;

/** A self-contained web page that can be shared with people who do not have the tool. */
public final class HtmlReportWriter implements ReportWriter {

    private static final String STYLE = """
            body { font: 15px/1.5 Arial, sans-serif; margin: 40px auto; max-width: 960px; padding: 0 20px; color: #1d2429; }
            h1 { font-size: 24px; margin-bottom: 4px; }
            table { border-collapse: collapse; width: 100%; margin-top: 24px; }
            th, td { text-align: left; padding: 8px 12px 8px 0; border-bottom: 1px solid #d9dee2; vertical-align: top; }
            td.path { color: #55616a; font-size: 13px; overflow-wrap: anywhere; }
            .HIGH { color: #b3261e; } .MEDIUM { color: #8a5a00; } .LOW { color: #2f6b3a; }
            """;

    @Override
    public String format() {
        return "html";
    }

    @Override
    public String toString() {
        return "Web page";
    }

    @Override
    public String write(ImpactReport report) {
        StringBuilder html = new StringBuilder("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"utf-8\">\n");
        html.append("<title>Impact of ").append(escape(report.change().describe())).append("</title>\n");
        html.append("<style>\n").append(STYLE).append("</style>\n</head>\n<body>\n");
        html.append("<h1>Impact of changing ").append(escape(report.change().describe())).append("</h1>\n");
        html.append(String.format(Locale.ROOT, "<p>%d of %d other types may be affected (%s).</p>\n",
                report.impacted().size(), Math.max(0, report.totalTypes() - 1), escape(report.strategy())));
        html.append("<table>\n<tr><th>Type</th><th>Risk</th><th>Steps away</th><th>Why</th></tr>\n");
        for (ImpactedType type : report.impacted()) {
            html.append("<tr><td>").append(escape(type.name()))
                    .append("</td><td class=\"").append(type.risk()).append("\">").append(type.risk())
                    .append("</td><td>").append(type.distance())
                    .append("</td><td class=\"path\">").append(escape(String.join(" -> ", type.path())))
                    .append("</td></tr>\n");
        }
        return html.append("</table>\n</body>\n</html>\n").toString();
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
