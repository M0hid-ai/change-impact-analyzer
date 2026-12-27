package library;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {

    private final CopyTracker copies = new CopyTracker();
    private final MessageLog log = new MessageLog();
    private final ReservationService service = new ReservationService(copies, new ReservationQueue(), log);

    @Test
    void refusesWhenACopyIsAvailable() {
        copies.addCopies(Fixtures.isbn(), 1);
        assertThrows(LibraryException.class, () -> service.reserve(Fixtures.student(), Fixtures.book()));
    }

    @Test
    void tellsTheNextMember() {
        assertEquals(1, service.reserve(Fixtures.student(), Fixtures.book()));
        service.bookReturned(Fixtures.book());
        assertEquals(List.of("Sana: Clean Rooms by Ada Vale is ready for you"), log.messages());
    }

    @Test
    void staysQuietWhenNobodyWaits() {
        service.bookReturned(Fixtures.book());
        assertTrue(log.messages().isEmpty());
    }
}
