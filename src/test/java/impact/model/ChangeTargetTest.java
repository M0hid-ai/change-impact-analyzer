package impact.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ChangeTargetTest {

    private static final MemberId TOTAL = new MemberId("shop.Cart", "total()");

    @Test
    void describesTypeOrMember() {
        assertEquals("shop.Cart", ChangeTarget.ofType("shop.Cart").describe());
        assertEquals("shop.Cart#total()", ChangeTarget.ofMember(TOTAL).describe());
    }

    @Test
    void rejectsMemberOfAnotherType() {
        assertThrows(IllegalArgumentException.class, () -> new ChangeTarget("shop.Shop", Optional.of(TOTAL)));
    }
}
