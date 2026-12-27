package impact.model;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TypeInfoTest {

    @Test
    void shortensTheName() {
        assertEquals("Cart", new TypeInfo("shop.Cart", "class", Path.of("Cart.java"), 5, List.of()).simpleName());
        assertEquals("Cart", new TypeInfo("Cart", "class", Path.of("Cart.java"), 5, List.of()).simpleName());
    }
}
