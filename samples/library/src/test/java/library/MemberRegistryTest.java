package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemberRegistryTest {

    private final MemberRegistry registry = new MemberRegistry();

    @Test
    void findsRegisteredMember() {
        registry.register(Fixtures.student());
        assertTrue(registry.isRegistered("S1"));
        assertEquals("Sana", registry.find("S1").name());
    }

    @Test
    void rejectsSecondRegistration() {
        registry.register(Fixtures.student());
        assertThrows(LibraryException.class, () -> registry.register(Fixtures.student()));
    }

    @Test
    void reportsUnknownMember() {
        assertFalse(registry.isRegistered("X"));
        assertThrows(LibraryException.class, () -> registry.find("X"));
    }
}
