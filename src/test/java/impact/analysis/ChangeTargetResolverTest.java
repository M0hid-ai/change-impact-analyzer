package impact.analysis;

import impact.ProjectFixture;
import impact.model.ProjectModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ChangeTargetResolverTest {

    @TempDir
    Path folder;

    private String resolve(String text) {
        ProjectModel project = ProjectFixture.shop(folder).file("shop/Twice.java",
                "package shop; class Twice { void go(int a) { } void go(String a, int b) { } }").parse();
        return new ChangeTargetResolver().resolve(project, text).describe();
    }

    @Test
    void acceptsShortForms() {
        assertEquals("shop.Price", resolve("Price"));
        assertEquals("shop.Price#cents", resolve("Price#cents"));
        assertEquals("shop.Price#currency()", resolve("shop.Price#currency"));
        assertEquals("shop.Twice#go(String,int)", resolve("Twice#go(String, int)"));
    }

    @Test
    void explainsProblems() {
        assertTrue(assertThrows(IllegalArgumentException.class, () -> resolve("Nope")).getMessage().contains("Nope"));
        assertTrue(assertThrows(IllegalArgumentException.class, () -> resolve("Price#x")).getMessage().contains("no member"));
        assertTrue(assertThrows(IllegalArgumentException.class, () -> resolve("Twice#go")).getMessage()
                .contains("go(int), go(String,int)"));
    }
}
