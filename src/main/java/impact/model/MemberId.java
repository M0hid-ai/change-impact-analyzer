package impact.model;

import java.util.Objects;

/**
 * Identifies a field, method or constructor inside a top-level type.
 *
 * @param type      fully qualified name of the top-level type
 * @param signature member signature, for example {@code borrow(Member,Book)}
 */
public record MemberId(String type, String signature) implements Comparable<MemberId> {

    public MemberId {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(signature, "signature");
    }

    @Override
    public int compareTo(MemberId other) {
        int byType = type.compareTo(other.type);
        return byType != 0 ? byType : signature.compareTo(other.signature);
    }

    @Override
    public String toString() {
        return type + "#" + signature;
    }
}
