package impact.report;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CsvReportWriterTest {

    @Test
    void quotesValuesWithCommas() {
        assertEquals("""
                type,risk,distance,path
                Cart,HIGH,1,Price -> Cart
                Shop,MEDIUM,2,"Price -> Cart#add(Price,int) -> Shop"
                """, new CsvReportWriter().write(Reports.sample()));
    }
}
