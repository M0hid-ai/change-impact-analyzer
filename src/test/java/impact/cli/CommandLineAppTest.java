package impact.cli;

import impact.ProjectFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CommandLineAppTest {

    @TempDir
    Path folder;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    private int run(String... args) {
        return new CommandLineApp(new PrintStream(out, true), new PrintStream(err, true)).run(args);
    }

    private String shop() {
        return ProjectFixture.shop(folder).root().toString();
    }

    @Test
    void listsTypesAndMembers() {
        assertEquals(CommandLineApp.OK, run("list", shop()));
        assertTrue(out.toString().contains("shop.Label (class, 4 lines)"));
        assertTrue(out.toString().contains("  add(Price)"));
    }

    @Test
    void usesMethodChainByDefault() {
        assertEquals(CommandLineApp.OK, run("analyze", shop(), "--change", "Price#currency"));
        assertTrue(out.toString().contains("Impacted: 1 of 3"));
    }

    @Test
    void acceptsStrategyAndFormat() {
        assertEquals(CommandLineApp.OK,
                run("analyze", shop(), "--change", "Price#currency", "--strategy", "class", "--format", "csv"));
        assertTrue(out.toString().contains("shop.Shop,HIGH,1"));
    }

    @Test
    void writesToAFile() throws IOException {
        Path file = folder.resolve("report.html");
        assertEquals(CommandLineApp.OK,
                run("analyze", shop(), "--change", "Price", "--format", "html", "--out", file.toString()));
        assertTrue(Files.readString(file).contains("shop.Cart"));
    }

    @Test
    void explainsBadUsage() {
        assertEquals(CommandLineApp.BAD_USAGE, run());
        assertEquals(CommandLineApp.BAD_USAGE, run("explode", shop()));
        assertEquals(CommandLineApp.BAD_USAGE, run("analyze", shop()));
        assertEquals(CommandLineApp.BAD_USAGE, run("analyze", shop(), "--change"));
        assertEquals(CommandLineApp.BAD_USAGE, run("analyze", shop(), "--colour", "red"));
        assertTrue(err.toString().contains("Usage:"));
    }

    @Test
    void reportsMissingFolder() {
        assertEquals(CommandLineApp.FAILED, run("list", folder.resolve("missing").toString()));
        assertTrue(err.toString().contains("Not a folder"));
    }

    @Test
    void warnsAboutCompileErrors() {
        new ProjectFixture(folder).file("Broken.java", "class Broken { Missing gone; }");
        assertEquals(CommandLineApp.OK, run("list", folder.toString()));
        assertTrue(err.toString().contains("1 compile error"));
    }
}
