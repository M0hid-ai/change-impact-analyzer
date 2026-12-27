package library;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** One book in the hands of one member. */
public record Loan(Member member, Book book, LocalDate due) {

    public static Loan startingOn(LocalDate day, Member member, Book book) {
        return new Loan(member, book, day.plusDays(member.type().loanDays()));
    }

    public boolean isOverdue(LocalDate today) {
        return today.isAfter(due);
    }

    public long daysLate(LocalDate today) {
        return isOverdue(today) ? ChronoUnit.DAYS.between(due, today) : 0;
    }
}
