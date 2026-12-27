package impact.analysis;

import impact.model.ChangeTarget;
import impact.model.MemberId;
import impact.model.ProjectModel;
import impact.model.TypeInfo;

import java.util.List;
import java.util.stream.Collectors;

/** Turns text such as {@code Book}, {@code Book#title} or {@code Book#rename(String)} into a change target. */
public final class ChangeTargetResolver {

    public ChangeTarget resolve(ProjectModel project, String text) {
        String[] parts = text.trim().split("#", 2);
        TypeInfo type = project.findType(parts[0])
                .orElseThrow(() -> new IllegalArgumentException("No single type matches '" + parts[0] + "'."));
        return parts.length == 1
                ? ChangeTarget.ofType(type.name())
                : ChangeTarget.ofMember(findMember(type, parts[1]));
    }

    private static MemberId findMember(TypeInfo type, String wanted) {
        String signature = wanted.replace(" ", "");
        List<MemberId> exact = type.members().stream()
                .filter(member -> member.signature().equals(signature))
                .toList();
        List<MemberId> matches = !exact.isEmpty() ? exact : type.members().stream()
                .filter(member -> member.signature().startsWith(signature + "("))
                .toList();
        if (matches.isEmpty()) {
            throw new IllegalArgumentException(type.simpleName() + " has no member '" + wanted + "'.");
        }
        if (matches.size() > 1) {
            throw new IllegalArgumentException("'" + wanted + "' is ambiguous. Choose one of: "
                    + matches.stream().map(MemberId::signature).collect(Collectors.joining(", ")));
        }
        return matches.get(0);
    }
}
