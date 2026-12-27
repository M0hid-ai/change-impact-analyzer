package library;

import java.util.HashMap;
import java.util.Map;

/** Registered members, by id. */
public final class MemberRegistry {

    private final Map<String, Member> members = new HashMap<>();

    public void register(Member member) {
        if (isRegistered(member.id())) {
            throw new LibraryException("Already registered: " + member.id());
        }
        members.put(member.id(), member);
    }

    public boolean isRegistered(String id) {
        return members.containsKey(id);
    }

    public Member find(String id) {
        if (!isRegistered(id)) {
            throw new LibraryException("Unknown member: " + id);
        }
        return members.get(id);
    }
}
