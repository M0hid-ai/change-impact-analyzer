package library;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

class SearchServiceTest {

    private final Catalog catalog = new Catalog();
    private final SearchService service = new SearchService(catalog);

    @BeforeEach
    void fillCatalog() {
        catalog.add(Fixtures.book());
        catalog.add(Fixtures.otherBook());
    }

    @Test
    void searchesTitlesIgnoringCase() {
        assertEquals("Clean Rooms", service.search(" clean ").get(0).title());
        assertEquals(1, service.search("CLEAN").size());
    }

    @Test
    void searchesAuthors() {
        assertEquals("Quiet Machines", service.search("finch").get(0).title());
    }

    @Test
    void returnsNothingForUnknownText() {
        assertTrue(service.search("zebra").isEmpty());
    }
}
