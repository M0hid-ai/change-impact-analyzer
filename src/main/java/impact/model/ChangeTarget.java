package impact.model;

import java.util.Objects;
import java.util.Optional;

/** The proposed change: a whole type, or one member of it. */
public record ChangeTarget(String type, Optional<MemberId> member) {

    public ChangeTarget {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(member, "member");
        if (member.isPresent() && !member.get().type().equals(type)) {
            throw new IllegalArgumentException(member.get() + " is not a member of " + type);
        }
    }

    public static ChangeTarget ofType(String type) {
        return new ChangeTarget(type, Optional.empty());
    }

    public static ChangeTarget ofMember(MemberId member) {
        return new ChangeTarget(member.type(), Optional.of(member));
    }

    public String describe() {
        return member.map(MemberId::toString).orElse(type);
    }
}
