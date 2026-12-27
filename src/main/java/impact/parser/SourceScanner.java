package impact.parser;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Finds the Java source files of a project. */
public final class SourceScanner {

    private static final Set<String> SKIPPED_FOLDERS = Set.of("out", "target", "build", "bin", "dist", "node_modules");
    private static final Path STANDARD_SOURCES = Path.of("src", "main", "java");

    /**
     * Lists source files below {@code root}. When the project uses the standard
     * {@code src/main/java} layout only production code is returned.
     */
    public List<Path> findSources(Path root) throws ProjectParseException {
        if (!Files.isDirectory(root)) {
            throw new ProjectParseException("Not a folder: " + root);
        }
        Path standard = root.resolve(STANDARD_SOURCES);
        Path start = Files.isDirectory(standard) ? standard : root;
        List<Path> sources = new ArrayList<>();
        try {
            Files.walkFileTree(start, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path folder, BasicFileAttributes attributes) {
                    return !folder.equals(start) && isSkipped(folder)
                            ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                    if (isAnalysable(file)) {
                        sources.add(file);
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            throw new ProjectParseException("Could not read " + start + ": " + e.getMessage(), e);
        }
        if (sources.isEmpty()) {
            throw new ProjectParseException("No Java source files found in " + start);
        }
        Collections.sort(sources);
        return sources;
    }

    private static boolean isSkipped(Path folder) {
        String name = folder.getFileName().toString();
        return name.startsWith(".") || SKIPPED_FOLDERS.contains(name);
    }

    private static boolean isAnalysable(Path file) {
        String name = file.getFileName().toString();
        return name.endsWith(".java") && !name.equals("module-info.java") && !name.equals("package-info.java");
    }
}
