package impact.report;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReportWritersTest {

    @Test
    void findsWritersByFormat() {
        assertEquals(3, ReportWriters.all().size());
        for (String format : new String[]{"txt", "csv", "html"}) {
            assertEquals(format, ReportWriters.byFormat(format).format());
        }
        assertEquals("Web page", ReportWriters.byFormat("HTML").toString());
        assertEquals("Plain text", ReportWriters.byFormat("txt").toString());
        assertEquals("CSV spreadsheet", ReportWriters.byFormat("csv").toString());
    }

    @Test
    void rejectsUnknownFormat() {
        assertThrows(IllegalArgumentException.class, () -> ReportWriters.byFormat("pdf"));
    }
}
