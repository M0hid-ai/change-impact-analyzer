package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    @Test
    void keepsItsDetails() {
        Member member = Fixtures.student();
        assertEquals("S1", member.id());
        assertEquals("Sana", member.name());
        assertEquals(MemberType.STUDENT, member.type());
    }

    @Test
    void stopsBorrowingAtTheLimit() {
        assertTrue(Fixtures.student().mayBorrowAnother(1));
        assertFalse(Fixtures.student().mayBorrowAnother(2));
    }
}
