package library;

import java.time.LocalDate;

/** Data shared by the tests. All people are fictional. */
final class Fixtures {

    static final LocalDate DAY = LocalDate.of(2026, 3, 2);

    private Fixtures() {
    }

    static Isbn isbn() {
        return new Isbn("978-0306406157");
    }

    static Isbn otherIsbn() {
        return new Isbn("9783161484100");
    }

    static Book book() {
        return new Book(isbn(), "Clean Rooms", "Ada Vale");
    }

    static Book otherBook() {
        return new Book(otherIsbn(), "Quiet Machines", "Omar Finch");
    }

    static Member student() {
        return new Member("S1", "Sana", MemberType.STUDENT);
    }

    static Member teacher() {
        return new Member("F1", "Bilal", MemberType.FACULTY);
    }

    static Loan loan() {
        return Loan.startingOn(DAY, student(), book());
    }
}
