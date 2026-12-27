package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CatalogTest {

    private final Catalog catalog = new Catalog();

    @Test
    void findsAddedBook() {
        catalog.add(Fixtures.book());
        assertEquals("Clean Rooms", catalog.find(Fixtures.isbn()).title());
    }

    @Test
    void rejectsDuplicates() {
        catalog.add(Fixtures.book());
        assertThrows(LibraryException.class, () -> catalog.add(Fixtures.book()));
    }

    @Test
    void reportsMissingBook() {
        LibraryException error = assertThrows(LibraryException.class, () -> catalog.find(Fixtures.isbn()));
        assertEquals("Not in catalog: 978-0306406157", error.getMessage());
    }

    @Test
    void listsAllBooks() {
        catalog.add(Fixtures.book());
        catalog.add(Fixtures.otherBook());
        assertEquals(2, catalog.all().size());
    }
}
