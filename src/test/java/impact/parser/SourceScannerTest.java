package impact.parser;

import impact.ProjectFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SourceScannerTest {

    @TempDir
    Path folder;

    private List<String> scan() throws ProjectParseException {
        return new SourceScanner().findSources(folder).stream()
                .map(file -> folder.relativize(file).toString().replace('\\', '/')).toList();
    }

    @Test
    void findsJavaFilesOnly() throws ProjectParseException {
        new ProjectFixture(folder).file("a/B.java", "").file("a/A.java", "").file("a/notes.txt", "");
        assertEquals(List.of("a/A.java", "a/B.java"), scan());
    }

    @Test
    void skipsBuildAndHiddenFolders() throws ProjectParseException {
        new ProjectFixture(folder).file("A.java", "").file("target/B.java", "").file(".git/C.java", "")
                .file("module-info.java", "");
        assertEquals(List.of("A.java"), scan());
    }

    @Test
    void prefersProductionSources() throws ProjectParseException {
        new ProjectFixture(folder).file("src/main/java/A.java", "").file("src/test/java/ATest.java", "");
        assertEquals(List.of("src/main/java/A.java"), scan());
    }

    @Test
    void explainsWhatIsWrong() {
        assertTrue(assertThrows(ProjectParseException.class, this::scan).getMessage().startsWith("No Java source"));
        assertTrue(assertThrows(ProjectParseException.class,
                () -> new SourceScanner().findSources(folder.resolve("missing"))).getMessage().startsWith("Not a folder"));
    }
}
