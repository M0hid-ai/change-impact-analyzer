package impact.parser;

import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.ElementFilter;
import javax.lang.model.util.Elements;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Knows which project methods override which, so that polymorphic calls can be followed. */
final class OverrideIndex {

    private final Elements elements;
    private final Set<TypeElement> projectTypes;
    private final Map<ExecutableElement, Set<ExecutableElement>> overriders = new HashMap<>();

    OverrideIndex(Elements elements, Collection<TypeElement> projectTypes) {
        this.elements = elements;
        this.projectTypes = new LinkedHashSet<>(projectTypes);
        for (TypeElement type : projectTypes) {
            for (ExecutableElement method : ElementFilter.methodsIn(type.getEnclosedElements())) {
                for (ExecutableElement overridden : overriddenBy(method, type)) {
                    overriders.computeIfAbsent(overridden, m -> new LinkedHashSet<>()).add(method);
                }
            }
        }
    }

    /** Project methods that may run when {@code method} is called through a reference. */
    Set<ExecutableElement> overridersOf(ExecutableElement method) {
        return overriders.getOrDefault(method, Set.of());
    }

    /** Project methods that {@code method} overrides or implements. */
    Set<ExecutableElement> overriddenBy(ExecutableElement method, TypeElement type) {
        Set<ExecutableElement> overridden = new LinkedHashSet<>();
        for (TypeElement ancestor : ancestorsOf(type)) {
            for (ExecutableElement candidate : ElementFilter.methodsIn(ancestor.getEnclosedElements())) {
                if (elements.overrides(method, candidate, type)) {
                    overridden.add(candidate);
                }
            }
        }
        return overridden;
    }

    /** Concrete project methods that {@code type} receives from its ancestors without overriding them. */
    List<ExecutableElement> inheritedMethods(TypeElement type) {
        return ElementFilter.methodsIn(elements.getAllMembers(type)).stream()
                .filter(method -> !method.getEnclosingElement().equals(type))
                .filter(method -> projectTypes.contains(method.getEnclosingElement()))
                .filter(method -> !method.getModifiers().contains(Modifier.ABSTRACT))
                .filter(method -> !method.getModifiers().contains(Modifier.STATIC))
                .toList();
    }

    /** All project types above {@code type} in the inheritance hierarchy. */
    Set<TypeElement> ancestorsOf(TypeElement type) {
        Set<TypeElement> ancestors = new LinkedHashSet<>();
        collectAncestors(type, ancestors);
        return ancestors;
    }

    private void collectAncestors(TypeElement type, Set<TypeElement> ancestors) {
        addAncestor(type.getSuperclass(), ancestors);
        type.getInterfaces().forEach(parent -> addAncestor(parent, ancestors));
    }

    private void addAncestor(TypeMirror parent, Set<TypeElement> ancestors) {
        if (parent instanceof DeclaredType declared) {
            Element element = declared.asElement();
            if (element.getKind() != ElementKind.OTHER
                    && element instanceof TypeElement ancestor
                    && projectTypes.contains(ancestor)
                    && ancestors.add(ancestor)) {
                collectAncestors(ancestor, ancestors);
            }
        }
    }
}
