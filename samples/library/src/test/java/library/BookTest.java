package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void keepsItsDetails() {
        Book book = Fixtures.book();
        assertEquals(Fixtures.isbn(), book.isbn());
        assertEquals("Clean Rooms", book.title());
        assertEquals("Ada Vale", book.author());
    }

    @Test
    void describesTitleAndAuthor() {
        assertEquals("Clean Rooms by Ada Vale", Fixtures.book().describe());
    }
}
