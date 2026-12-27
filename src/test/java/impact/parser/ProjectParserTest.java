package impact.parser;

import impact.ProjectFixture;
import impact.model.DependencyKind;
import impact.model.MemberId;
import impact.model.ProjectModel;
import impact.model.TypeInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ProjectParserTest {

    @TempDir
    Path folder;

    private Set<DependencyKind> link(ProjectModel project, String from, String to) {
        return project.memberGraph().dependenciesOf(member(from)).getOrDefault(member(to), Set.of());
    }

    private static MemberId member(String text) {
        String[] parts = text.split("#");
        return new MemberId(parts[0], parts[1]);
    }

    @Test
    void describesTypes() {
        ProjectModel project = ProjectFixture.shop(folder).parse();
        TypeInfo price = project.findType("Price").orElseThrow();
        assertEquals("class", price.form());
        assertEquals(7, price.lines());
        assertTrue(price.members().contains(member("shop.Price#Price(int)")));
        assertTrue(project.warnings().isEmpty());
    }

    @Test
    void linksTypes() {
        ProjectModel project = ProjectFixture.shop(folder).parse();
        assertEquals(Set.of("shop.Cart", "shop.Shop"), project.typeGraph().dependentsOf("shop.Price").keySet());
        assertTrue(project.typeGraph().dependentsOf("shop.Label").isEmpty());
    }

    @Test
    void linksMembers() {
        ProjectModel project = ProjectFixture.shop(folder).parse();
        assertEquals(Set.of(DependencyKind.CALLS), link(project, "shop.Cart#add(Price)", "shop.Price#cents()"));
        assertEquals(Set.of(DependencyKind.CREATES), link(project, "shop.Shop#buy(int)", "shop.Price#Price(int)"));
        assertEquals(Set.of(DependencyKind.USES_FIELD), link(project, "shop.Cart#total()", "shop.Cart#total"));
        assertEquals(Set.of(), link(project, "shop.Shop#checkout()", "shop.Price#cents()"));
    }

    @Test
    void followsPolymorphicCalls() {
        ProjectModel project = new ProjectFixture(folder)
                .file("Shape.java", "interface Shape { double area(); }")
                .file("Square.java", "class Square implements Shape { public double area() { return 4; } }")
                .file("Report.java", "class Report { double sum(Shape s) { return s.area(); } }").parse();
        assertEquals(Set.of(DependencyKind.DISPATCHES), link(project, "Report#sum(Shape)", "Square#area()"));
        assertEquals(Set.of(DependencyKind.OVERRIDES), link(project, "Square#area()", "Shape#area()"));
        assertTrue(project.typeGraph().dependenciesOf("Square").get("Shape").contains(DependencyKind.IMPLEMENTS));
    }

    @Test
    void linksInheritedMethods() {
        ProjectModel project = new ProjectFixture(folder)
                .file("Base.java", "class Base { int size() { return 1; } int own() { return 2; } }")
                .file("Child.java", "class Child extends Base { int own() { return super.own(); } }").parse();
        assertEquals(Set.of(DependencyKind.INHERITS), link(project, "Child#size()", "Base#size()"));
        assertEquals(Set.of(DependencyKind.OVERRIDES, DependencyKind.CALLS), link(project, "Child#own()", "Base#own()"));
        assertTrue(project.typeGraph().dependenciesOf("Child").get("Base").contains(DependencyKind.EXTENDS));
    }

    @Test
    void understandsModernJava() {
        ProjectModel project = new ProjectFixture(folder)
                .file("Point.java", "record Point(int x, int[] ys) { static int count; static { count = Util.ZERO; } }")
                .file("Util.java", "class Util { static final int ZERO = 0; static int x(Point p) { return p.x(); } }")
                .file("Run.java", """
                        class Run {
                            static class Inner { int go(Point p) { return p.x(); } }
                            java.util.function.Function<Point, Integer> f = Util::x;
                            Runnable r = new Runnable() { public void run() { Util.x(null); } };
                        }
                        """).parse();
        assertEquals(Set.of(DependencyKind.USES_FIELD), link(project, "Point#x()", "Point#x"));
        assertEquals(Set.of(DependencyKind.CALLS), link(project, "Run#Inner.go(Point)", "Point#x()"));
        assertEquals(Set.of(DependencyKind.CALLS), link(project, "Run#f", "Util#x(Point)"));
        assertEquals(Set.of(DependencyKind.CALLS), link(project, "Run#r", "Util#x(Point)"));
        assertEquals(Set.of(DependencyKind.USES_FIELD), link(project, "Point#<static init>", "Util#ZERO"));
        assertTrue(project.memberGraph().contains(member("Point#Point(int,int[])")));
    }

    @Test
    void ignoresUnusedImports() {
        ProjectModel project = new ProjectFixture(folder)
                .file("a/A.java", "package a; public class A { }")
                .file("b/B.java", "package b; import a.A; public class B { }").parse();
        assertTrue(project.typeGraph().dependentsOf("a.A").isEmpty());
    }

    @Test
    void survivesCompileErrors() {
        ProjectModel project = new ProjectFixture(folder)
                .file("A.java", "class A { int one() { return 1; } Missing gone; }")
                .file("B.java", "class B { int two(A a) { return a.one(); } }").parse();
        assertEquals(1, project.warnings().size());
        assertEquals(Set.of(DependencyKind.CALLS), link(project, "B#two(A)", "A#one()"));
    }

    @Test
    void rejectsFilesWithoutTypes() {
        new ProjectFixture(folder).file("Empty.java", "// nothing here");
        assertThrows(ProjectParseException.class, () -> new ProjectParser().parse(folder));
    }
}
