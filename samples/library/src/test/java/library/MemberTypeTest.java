package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemberTypeTest {

    @Test
    void studentsHaveShorterLoans() {
        assertEquals(14, MemberType.STUDENT.loanDays());
        assertEquals(60, MemberType.FACULTY.loanDays());
    }

    @Test
    void facultyMayBorrowMore() {
        assertEquals(2, MemberType.STUDENT.loanLimit());
        assertEquals(5, MemberType.FACULTY.loanLimit());
    }
}
