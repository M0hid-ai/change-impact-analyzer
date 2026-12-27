package impact.parser;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreePath;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.Trees;
import impact.model.DependencyGraph;
import impact.model.DependencyKind;
import impact.model.MemberId;
import impact.model.ProjectModel;
import impact.model.TypeInfo;

import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.RecordComponentElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.ElementFilter;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Builds a {@link ProjectModel} from Java source code.
 *
 * <p>The JDK's own compiler resolves every name, so overloads, inheritance and generics
 * are understood exactly as the compiler understands them. No class files are written.
 */
public final class ProjectParser {

    private final SourceScanner scanner = new SourceScanner();

    public ProjectModel parse(Path root) throws ProjectParseException {
        List<Path> sources = scanner.findSources(root);
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new ProjectParseException("This tool needs a JDK. The current Java runtime has no compiler.");
        }
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager files =
                     compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            JavacTask task = (JavacTask) compiler.getTask(null, files, diagnostics,
                    List.of("-proc:none", "-Xlint:none"), null, files.getJavaFileObjectsFromPaths(sources));
            List<CompilationUnitTree> units = new ArrayList<>();
            task.parse().forEach(units::add);
            task.analyze();
            return buildModel(task, units, describe(diagnostics));
        } catch (IOException e) {
            throw new ProjectParseException("Could not read the source files: " + e.getMessage(), e);
        }
    }

    private static List<String> describe(DiagnosticCollector<JavaFileObject> diagnostics) {
        return diagnostics.getDiagnostics().stream()
                .filter(diagnostic -> diagnostic.getKind() == Diagnostic.Kind.ERROR)
                .map(diagnostic -> "line " + diagnostic.getLineNumber() + ": "
                        + diagnostic.getMessage(Locale.ENGLISH).lines().findFirst().orElse(""))
                .toList();
    }

    private static ProjectModel buildModel(JavacTask task, List<CompilationUnitTree> units, List<String> warnings)
            throws ProjectParseException {
        Trees trees = Trees.instance(task);
        ElementNames names = new ElementNames(task.getTypes());
        Map<TypeElement, CompilationUnitTree> declared = declaredTypes(trees, units);
        if (declared.isEmpty()) {
            throw new ProjectParseException("The Java files declare no types that can be analysed.");
        }

        DependencyGraph<String> typeGraph = new DependencyGraph<>();
        DependencyGraph<MemberId> memberGraph = new DependencyGraph<>();
        Map<String, List<MemberId>> members = new LinkedHashMap<>();
        for (TypeElement type : declared.keySet()) {
            String top = ElementNames.topLevelType(type).getQualifiedName().toString();
            typeGraph.addNode(top);
            List<MemberId> own = members.computeIfAbsent(top, name -> new ArrayList<>());
            for (Element element : type.getEnclosedElements()) {
                if (ElementNames.isMember(element)) {
                    MemberId id = names.idOf(element);
                    memberGraph.addNode(id);
                    own.add(id);
                }
            }
        }

        OverrideIndex overrides = new OverrideIndex(task.getElements(), declared.keySet());
        declared.keySet().forEach(type -> linkHierarchy(type, names, overrides, typeGraph, memberGraph));

        Set<String> projectTypes = new TreeSet<>(members.keySet());
        DependencyCollector collector =
                new DependencyCollector(trees, names, overrides, projectTypes, typeGraph, memberGraph);
        units.forEach(unit -> collector.scan(unit, null));

        return new ProjectModel(describeTypes(declared, members), typeGraph, memberGraph, warnings);
    }

    private static Map<TypeElement, CompilationUnitTree> declaredTypes(Trees trees, List<CompilationUnitTree> units) {
        Map<TypeElement, CompilationUnitTree> found = new LinkedHashMap<>();
        for (CompilationUnitTree unit : units) {
            new TreePathScanner<Void, Void>() {
                @Override
                public Void visitClass(ClassTree tree, Void unused) {
                    TreePath path = getCurrentPath();
                    if (trees.getElement(path) instanceof TypeElement type && ElementNames.isNamedType(type)) {
                        found.put(type, unit);
                    }
                    return super.visitClass(tree, unused);
                }
            }.scan(unit, null);
        }
        return found;
    }

    private static void linkHierarchy(TypeElement type, ElementNames names, OverrideIndex overrides,
                                      DependencyGraph<String> typeGraph, DependencyGraph<MemberId> memberGraph) {
        linkParent(type, type.getSuperclass(), DependencyKind.EXTENDS, typeGraph);
        for (TypeMirror parent : type.getInterfaces()) {
            linkParent(type, parent, DependencyKind.IMPLEMENTS, typeGraph);
        }
        for (ExecutableElement method : ElementFilter.methodsIn(type.getEnclosedElements())) {
            for (ExecutableElement overridden : overrides.overriddenBy(method, type)) {
                memberGraph.addDependency(names.idOf(method), names.idOf(overridden), DependencyKind.OVERRIDES);
            }
        }
        for (ExecutableElement inherited : overrides.inheritedMethods(type)) {
            memberGraph.addDependency(names.idIn(type, inherited), names.idOf(inherited), DependencyKind.INHERITS);
        }
        for (RecordComponentElement component : type.getRecordComponents()) {
            type.getEnclosedElements().stream()
                    .filter(element -> element.getKind().isField())
                    .filter(field -> field.getSimpleName().equals(component.getSimpleName()))
                    .forEach(field -> memberGraph.addDependency(
                            names.idOf(component.getAccessor()), names.idOf(field), DependencyKind.USES_FIELD));
        }
    }

    private static void linkParent(TypeElement type, TypeMirror parent, DependencyKind kind,
                                   DependencyGraph<String> typeGraph) {
        if (parent instanceof DeclaredType declared) {
            String child = ElementNames.topLevelType(type).getQualifiedName().toString();
            String parentName = ElementNames.topLevelType(declared.asElement()).getQualifiedName().toString();
            if (typeGraph.contains(parentName)) {
                typeGraph.addDependency(child, parentName, kind);
            }
        }
    }

    private static List<TypeInfo> describeTypes(Map<TypeElement, CompilationUnitTree> declared,
                                                Map<String, List<MemberId>> members) {
        List<TypeInfo> infos = new ArrayList<>();
        declared.forEach((type, unit) -> {
            String name = type.getQualifiedName().toString();
            if (members.containsKey(name)) {
                infos.add(new TypeInfo(name, type.getKind().name().toLowerCase(Locale.ROOT),
                        Path.of(unit.getSourceFile().toUri()), countLines(unit), members.get(name)));
            }
        });
        return infos;
    }

    private static int countLines(CompilationUnitTree unit) {
        try {
            return (int) unit.getSourceFile().getCharContent(true).toString().lines().count();
        } catch (IOException e) {
            return 0; // the size is informational only
        }
    }
}
