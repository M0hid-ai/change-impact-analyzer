package impact.report;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextReportWriterTest {

    @Test
    void groupsByRisk() {
        assertEquals("""
                Change:   Price
                Strategy: Class chain
                Impacted: 2 of 4 other types (50%)

                HIGH risk
                  Cart
                      Price -> Cart

                MEDIUM risk
                  Shop
                      Price -> Cart#add(Price,int) -> Shop
                """, new TextReportWriter().write(Reports.sample()));
    }
}
