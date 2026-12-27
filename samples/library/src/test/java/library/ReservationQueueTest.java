package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReservationQueueTest {

    private final ReservationQueue queue = new ReservationQueue();

    @Test
    void servesInOrder() {
        assertEquals(1, queue.join(Fixtures.isbn(), Fixtures.student()));
        assertEquals(2, queue.join(Fixtures.isbn(), Fixtures.teacher()));
        assertEquals("S1", queue.next(Fixtures.isbn()).orElseThrow().id());
        assertEquals(1, queue.length(Fixtures.isbn()));
    }

    @Test
    void rejectsJoiningTwice() {
        queue.join(Fixtures.isbn(), Fixtures.student());
        assertThrows(LibraryException.class, () -> queue.join(Fixtures.isbn(), Fixtures.student()));
    }

    @Test
    void isEmptyForUnknownBook() {
        assertTrue(queue.next(Fixtures.isbn()).isEmpty());
        assertEquals(0, queue.length(Fixtures.isbn()));
    }
}
