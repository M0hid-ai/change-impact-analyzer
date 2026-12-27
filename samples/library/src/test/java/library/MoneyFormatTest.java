package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoneyFormatTest {

    @Test
    void showsTwoDecimals() {
        assertEquals("1.05", MoneyFormat.format(105));
        assertEquals("0.50", MoneyFormat.format(50));
    }
}
