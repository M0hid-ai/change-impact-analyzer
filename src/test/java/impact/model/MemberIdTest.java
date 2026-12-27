package impact.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemberIdTest {

    @Test
    void printsTypeAndSignature() {
        assertEquals("shop.Cart#total()", new MemberId("shop.Cart", "total()").toString());
    }

    @Test
    void sortsByTypeThenSignature() {
        MemberId first = new MemberId("A", "z()");
        assertTrue(first.compareTo(new MemberId("B", "a()")) < 0);
        assertTrue(first.compareTo(new MemberId("A", "a()")) > 0);
        assertEquals(0, first.compareTo(new MemberId("A", "z()")));
    }

    @Test
    void needsBothParts() {
        assertThrows(NullPointerException.class, () -> new MemberId(null, "a()"));
        assertThrows(NullPointerException.class, () -> new MemberId("A", null));
    }
}
