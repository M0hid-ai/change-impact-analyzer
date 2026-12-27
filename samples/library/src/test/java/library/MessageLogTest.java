package library;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MessageLogTest {

    @Test
    void keepsMessagesInOrder() {
        MessageLog log = new MessageLog();
        log.send(Fixtures.student(), "first");
        log.send(Fixtures.teacher(), "second");
        assertEquals(List.of("Sana: first", "Bilal: second"), log.messages());
    }
}
