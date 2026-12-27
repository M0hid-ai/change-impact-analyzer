package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CopyTrackerTest {

    private final CopyTracker copies = new CopyTracker();

    @Test
    void countsCopies() {
        copies.addCopies(Fixtures.isbn(), 2);
        copies.take(Fixtures.isbn());
        assertEquals(1, copies.available(Fixtures.isbn()));
        copies.putBack(Fixtures.isbn());
        assertEquals(2, copies.available(Fixtures.isbn()));
    }

    @Test
    void cannotTakeFromEmptyShelf() {
        assertThrows(LibraryException.class, () -> copies.take(Fixtures.isbn()));
    }

    @Test
    void needsAtLeastOneCopy() {
        assertThrows(LibraryException.class, () -> copies.addCopies(Fixtures.isbn(), 0));
    }
}
