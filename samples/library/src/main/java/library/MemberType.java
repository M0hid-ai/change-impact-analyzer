package library;

/** Borrowing rules for each kind of member. */
public enum MemberType {
    STUDENT(2, 14),
    FACULTY(5, 60);

    private final int loanLimit;
    private final int loanDays;

    MemberType(int loanLimit, int loanDays) {
        this.loanLimit = loanLimit;
        this.loanDays = loanDays;
    }

    public int loanLimit() {
        return loanLimit;
    }

    public int loanDays() {
        return loanDays;
    }
}
