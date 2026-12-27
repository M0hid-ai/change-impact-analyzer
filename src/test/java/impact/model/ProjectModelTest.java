package impact.model;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProjectModelTest {

    private final ProjectModel project = new ProjectModel(
            List.of(type("b.Item"), type("a.Item"), type("a.Cart")),
            new DependencyGraph<>(), new DependencyGraph<>(), List.of("line 1: oops"));

    private static TypeInfo type(String name) {
        return new TypeInfo(name, "class", Path.of("X.java"), 1, List.of());
    }

    @Test
    void findsByFullOrSimpleName() {
        assertEquals("a.Cart", project.findType("a.Cart").orElseThrow().name());
        assertEquals("a.Cart", project.findType("Cart").orElseThrow().name());
    }

    @Test
    void refusesAmbiguousOrUnknownNames() {
        assertTrue(project.findType("Item").isEmpty());
        assertTrue(project.findType("Nothing").isEmpty());
    }

    @Test
    void listsTypesInOrder() {
        assertEquals(List.of("a.Cart", "a.Item", "b.Item"), project.types().stream().map(TypeInfo::name).toList());
        assertEquals(1, project.warnings().size());
        assertEquals(0, project.typeGraph().nodeCount());
        assertEquals(0, project.memberGraph().nodeCount());
    }
}
