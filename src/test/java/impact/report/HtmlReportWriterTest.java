package impact.report;

import impact.model.ChangeTarget;
import impact.model.ImpactReport;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HtmlReportWriterTest {

    @Test
    void writesOneRowPerType() {
        String html = new HtmlReportWriter().write(Reports.sample());
        assertTrue(html.startsWith("<!DOCTYPE html>"));
        assertEquals(3, html.split("<tr>", -1).length - 1);
        assertTrue(html.contains("2 of 4 other types"));
        assertTrue(html.contains("<td class=\"MEDIUM\">MEDIUM</td><td>2</td>"));
    }

    @Test
    void escapesSpecialCharacters() {
        String html = new HtmlReportWriter().write(
                new ImpactReport(ChangeTarget.ofType("A<b>&\"c\""), "Test", List.of(), 1));
        assertTrue(html.contains("A&lt;b&gt;&amp;&quot;c&quot;"));
        assertFalse(html.contains("A<b>"));
    }
}
