package impact.parser;

import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.SourcePositions;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.Trees;
import impact.model.MemberId;

import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Finds where every method body and method name sits in the source text, so the experiment can change them. */
public final class MethodSites {

    /** One method with a body. Offsets are character positions in the file. */
    public record Site(MemberId id, Path file, int nameStart, int nameEnd, int bodyStart, int bodyEnd, String stub) {

        /** Keeps the signature but replaces the behaviour with a default result. */
        public String withStubbedBody(String source) {
            return source.substring(0, bodyStart) + stub + source.substring(bodyEnd);
        }

        /** Gives the method a new name without updating its callers. */
        public String withNewName(String source) {
            return source.substring(0, nameEnd) + "Renamed" + source.substring(nameEnd);
        }

        /** True when stubbing would not change anything. */
        public boolean alreadyStub(String source) {
            return source.substring(bodyStart, bodyEnd).replaceAll("\\s", "").equals(stub.replaceAll("\\s", ""));
        }
    }

    private MethodSites() {
    }

    public static List<Site> find(List<Path> sources) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        List<Site> sites = new ArrayList<>();
        try (StandardJavaFileManager files = compiler.getStandardFileManager(null, null, StandardCharsets.UTF_8)) {
            JavacTask task = (JavacTask) compiler.getTask(null, files, null, List.of("-proc:none"), null,
                    files.getJavaFileObjectsFromPaths(sources));
            List<CompilationUnitTree> units = new ArrayList<>();
            task.parse().forEach(units::add);
            task.analyze();
            Trees trees = Trees.instance(task);
            ElementNames names = new ElementNames(task.getTypes());
            for (CompilationUnitTree unit : units) {
                String source = unit.getSourceFile().getCharContent(true).toString();
                Path file = Path.of(unit.getSourceFile().toUri());
                new TreePathScanner<Void, Void>() {
                    @Override
                    public Void visitMethod(MethodTree tree, Void unused) {
                        Element element = trees.getElement(getCurrentPath());
                        if (element instanceof ExecutableElement method && element.getKind() == ElementKind.METHOD
                                && ElementNames.isMember(element) && tree.getBody() != null) {
                            SourcePositions positions = trees.getSourcePositions();
                            String name = tree.getName().toString();
                            int typeEnd = (int) positions.getEndPosition(unit, tree.getReturnType());
                            int nameStart = source.indexOf(name, typeEnd);
                            sites.add(new Site(names.idOf(element), file, nameStart, nameStart + name.length(),
                                    (int) positions.getStartPosition(unit, tree.getBody()),
                                    (int) positions.getEndPosition(unit, tree.getBody()), stubFor(method)));
                        }
                        return super.visitMethod(tree, unused);
                    }
                }.scan(unit, null);
            }
        }
        return sites;
    }

    private static String stubFor(ExecutableElement method) {
        return switch (method.getReturnType().getKind()) {
            case VOID -> "{ }";
            case BOOLEAN -> "{ return false; }";
            case BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, CHAR -> "{ return 0; }";
            default -> "{ return null; }";
        };
    }
}
