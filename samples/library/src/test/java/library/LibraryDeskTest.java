package library;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LibraryDeskTest {

    private final MessageLog log = new MessageLog();
    private final LibraryDesk desk = new LibraryDesk(new GraceFinePolicy(50, 1000, 2), log);

    @BeforeEach
    void openLibrary() {
        desk.addBook(Fixtures.book(), 1);
        desk.join(Fixtures.student());
        desk.join(Fixtures.teacher());
    }

    @Test
    void lendsAndTakesBack() {
        assertEquals(Fixtures.DAY.plusDays(14), desk.borrow("S1", Fixtures.isbn(), Fixtures.DAY));
        assertEquals("No fine", desk.giveBack("S1", Fixtures.isbn(), Fixtures.DAY.plusDays(15)));
    }

    @Test
    void lateReturnIsFinedAndPayable() {
        desk.borrow("S1", Fixtures.isbn(), Fixtures.DAY);
        assertEquals("Fine: 1.00", desk.giveBack("S1", Fixtures.isbn(), Fixtures.DAY.plusDays(18)));
        desk.payFine("S1", 100);
        assertEquals(Fixtures.DAY.plusDays(34), desk.borrow("S1", Fixtures.isbn(), Fixtures.DAY.plusDays(20)));
    }

    @Test
    void nextReaderIsTold() {
        desk.borrow("S1", Fixtures.isbn(), Fixtures.DAY);
        assertEquals(1, desk.reserve("F1", Fixtures.isbn()));
        desk.giveBack("S1", Fixtures.isbn(), Fixtures.DAY);
        assertEquals(List.of("Bilal: Clean Rooms by Ada Vale is ready for you"), log.messages());
    }

    @Test
    void findsBooks() {
        assertEquals(List.of("Clean Rooms by Ada Vale"), desk.find("rooms"));
    }
}
