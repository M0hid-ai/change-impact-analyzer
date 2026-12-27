package impact.parser;

import impact.model.MemberId;

import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.NestingKind;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Types;
import java.util.stream.Collectors;

/** Turns compiler elements into the stable names used by the project model. */
final class ElementNames {

    private final Types types;

    ElementNames(Types types) {
        this.types = types;
    }

    /** The outermost type around an element, or null for packages and modules. */
    static TypeElement topLevelType(Element element) {
        TypeElement found = null;
        for (Element current = element; current != null; current = current.getEnclosingElement()) {
            if (current instanceof TypeElement type) {
                found = type;
            }
        }
        return found;
    }

    /** True for top-level and member types, false for local and anonymous ones. */
    static boolean isNamedType(Element element) {
        return element instanceof TypeElement type
                && (type.getNestingKind() == NestingKind.TOP_LEVEL || type.getNestingKind() == NestingKind.MEMBER);
    }

    /** True when the element is a field, method or constructor of a named type. */
    static boolean isMember(Element element) {
        return switch (element.getKind()) {
            case FIELD, ENUM_CONSTANT, METHOD, CONSTRUCTOR -> isNamedType(element.getEnclosingElement());
            default -> false;
        };
    }

    MemberId idOf(Element member) {
        return idIn((TypeElement) member.getEnclosingElement(), member);
    }

    /** Names a member as seen from {@code type}, which may have inherited it. */
    MemberId idIn(TypeElement type, Element member) {
        TypeElement top = topLevelType(type);
        String topName = top.getQualifiedName().toString();
        String nesting = type.equals(top)
                ? "" : type.getQualifiedName().toString().substring(topName.length() + 1) + ".";
        return new MemberId(topName, nesting + signature(type, member));
    }

    private String signature(TypeElement type, Element member) {
        if (!(member instanceof ExecutableElement method)) {
            return member.getSimpleName().toString();
        }
        String name = member.getKind() == ElementKind.CONSTRUCTOR
                ? type.getSimpleName().toString() : member.getSimpleName().toString();
        return method.getParameters().stream()
                .map(parameter -> simpleName(parameter.asType()))
                .collect(Collectors.joining(",", name + "(", ")"));
    }

    private String simpleName(TypeMirror type) {
        TypeMirror erased = types.erasure(type);
        if (erased instanceof ArrayType array) {
            return simpleName(array.getComponentType()) + "[]";
        }
        if (erased instanceof DeclaredType declared) {
            return declared.asElement().getSimpleName().toString();
        }
        return erased.toString();
    }
}
