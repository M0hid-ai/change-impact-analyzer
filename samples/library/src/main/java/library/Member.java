package library;

/** A person who may borrow books. */
public final class Member {

    private final String id;
    private final String name;
    private final MemberType type;

    public Member(String id, String name, MemberType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public MemberType type() {
        return type;
    }

    public boolean mayBorrowAnother(int openLoans) {
        return openLoans < type.loanLimit();
    }
}
