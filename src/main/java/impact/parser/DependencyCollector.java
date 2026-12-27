package impact.parser;

import com.sun.source.tree.BlockTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.ImportTree;
import com.sun.source.tree.MemberReferenceTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.Trees;
import impact.model.DependencyGraph;
import impact.model.DependencyKind;
import impact.model.MemberId;

import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import java.util.Set;

/** Walks source code and records every reference from one project type or member to another. */
final class DependencyCollector extends TreePathScanner<Void, Void> {

    private static final Set<String> PSEUDO_FIELDS = Set.of("this", "super", "class");

    private final Trees trees;
    private final ElementNames names;
    private final OverrideIndex overrides;
    private final Set<String> projectTypes;
    private final DependencyGraph<String> typeGraph;
    private final DependencyGraph<MemberId> memberGraph;

    private String currentType;
    private MemberId currentMember;

    DependencyCollector(Trees trees, ElementNames names, OverrideIndex overrides, Set<String> projectTypes,
                        DependencyGraph<String> typeGraph, DependencyGraph<MemberId> memberGraph) {
        this.trees = trees;
        this.names = names;
        this.overrides = overrides;
        this.projectTypes = projectTypes;
        this.typeGraph = typeGraph;
        this.memberGraph = memberGraph;
    }

    @Override
    public Void visitImport(ImportTree tree, Void unused) {
        return null; // an import on its own is not a use
    }

    @Override
    public Void visitClass(ClassTree tree, Void unused) {
        Element element = trees.getElement(getCurrentPath());
        if (!ElementNames.isNamedType(element)) {
            return super.visitClass(tree, unused); // anonymous code belongs to the member around it
        }
        String outerType = currentType;
        MemberId outerMember = currentMember;
        currentType = ElementNames.topLevelType(element).getQualifiedName().toString();
        currentMember = null;
        super.visitClass(tree, unused);
        currentType = outerType;
        currentMember = outerMember;
        return null;
    }

    @Override
    public Void visitMethod(MethodTree tree, Void unused) {
        return insideMember(() -> super.visitMethod(tree, unused));
    }

    @Override
    public Void visitVariable(VariableTree tree, Void unused) {
        return insideMember(() -> super.visitVariable(tree, unused));
    }

    @Override
    public Void visitBlock(BlockTree tree, Void unused) {
        boolean initializer = currentMember == null
                && getCurrentPath().getParentPath().getLeaf() instanceof ClassTree;
        if (!initializer) {
            return super.visitBlock(tree, unused);
        }
        currentMember = new MemberId(currentType, tree.isStatic() ? "<static init>" : "<init>");
        super.visitBlock(tree, unused);
        currentMember = null;
        return null;
    }

    private Void insideMember(Runnable visit) {
        Element element = trees.getElement(getCurrentPath());
        MemberId outer = currentMember;
        if (element != null && ElementNames.isMember(element)) {
            currentMember = names.idOf(element);
        }
        visit.run();
        currentMember = outer;
        return null;
    }

    @Override
    public Void visitIdentifier(IdentifierTree tree, Void unused) {
        record(trees.getElement(getCurrentPath()), true);
        return super.visitIdentifier(tree, unused);
    }

    @Override
    public Void visitMemberSelect(MemberSelectTree tree, Void unused) {
        record(trees.getElement(getCurrentPath()), !isSuper(tree.getExpression()));
        return super.visitMemberSelect(tree, unused);
    }

    @Override
    public Void visitMemberReference(MemberReferenceTree tree, Void unused) {
        record(trees.getElement(getCurrentPath()), !isSuper(tree.getQualifierExpression()));
        return super.visitMemberReference(tree, unused);
    }

    @Override
    public Void visitNewClass(NewClassTree tree, Void unused) {
        record(trees.getElement(getCurrentPath()), false);
        return super.visitNewClass(tree, unused);
    }

    private static boolean isSuper(Tree expression) {
        return expression instanceof IdentifierTree identifier && identifier.getName().contentEquals("super");
    }

    private void record(Element target, boolean polymorphic) {
        if (target == null || currentType == null || PSEUDO_FIELDS.contains(target.getSimpleName().toString())) {
            return;
        }
        DependencyKind kind = kindOf(target);
        TypeElement owner = ElementNames.topLevelType(target);
        if (kind == null || owner == null || !projectTypes.contains(owner.getQualifiedName().toString())) {
            return;
        }
        typeGraph.addDependency(currentType, owner.getQualifiedName().toString(), kind);
        if (currentMember == null || !ElementNames.isMember(target)) {
            return;
        }
        memberGraph.addDependency(currentMember, names.idOf(target), kind);
        if (polymorphic && target instanceof ExecutableElement method) {
            for (ExecutableElement overrider : overrides.overridersOf(method)) {
                if (ElementNames.isMember(overrider)) {
                    memberGraph.addDependency(currentMember, names.idOf(overrider), DependencyKind.DISPATCHES);
                }
            }
        }
    }

    private static DependencyKind kindOf(Element element) {
        return switch (element.getKind()) {
            case METHOD -> DependencyKind.CALLS;
            case CONSTRUCTOR -> DependencyKind.CREATES;
            case FIELD, ENUM_CONSTANT -> DependencyKind.USES_FIELD;
            case CLASS, INTERFACE, ENUM, RECORD, ANNOTATION_TYPE -> DependencyKind.USES_TYPE;
            default -> null;
        };
    }
}
