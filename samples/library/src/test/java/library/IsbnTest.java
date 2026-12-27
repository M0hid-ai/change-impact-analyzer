package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IsbnTest {

    @Test
    void removesDashes() {
        assertEquals("9780306406157", Fixtures.isbn().digits());
    }

    @Test
    void rejectsWrongCheckDigit() {
        assertThrows(LibraryException.class, () -> new Isbn("9780306406158"));
    }

    @Test
    void rejectsLetters() {
        assertThrows(LibraryException.class, () -> new Isbn("97803064061AB"));
    }

    @Test
    void formatsWithPrefix() {
        assertEquals("978-0306406157", Fixtures.isbn().formatted());
    }
}
