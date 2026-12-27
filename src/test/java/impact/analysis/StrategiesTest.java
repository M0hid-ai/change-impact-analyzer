package impact.analysis;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StrategiesTest {

    @Test
    void offersThreeStrategies() {
        assertEquals(List.of("direct", "class", "method"), Strategies.all().stream().map(ImpactStrategy::id).toList());
        assertEquals("Class chain", Strategies.byId("CLASS").displayName());
    }

    @Test
    void namesTheChoicesWhenUnknown() {
        String message = assertThrows(IllegalArgumentException.class, () -> Strategies.byId("magic")).getMessage();
        assertTrue(message.contains("direct, class, method"), message);
    }
}
