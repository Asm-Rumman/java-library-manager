package library;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** One borrowed copy: who has it, when it is due, and (once closed) when it came back. */
public class Loan {
    private final Book book;
    private final Member member;
    private final LocalDate borrowedOn;
    private final LocalDate dueOn;
    private LocalDate returnedOn;

    public Loan(Book book, Member member, LocalDate borrowedOn, int loanDays) {
        this.book = book;
        this.member = member;
        this.borrowedOn = borrowedOn;
        this.dueOn = borrowedOn.plusDays(loanDays);
    }

    public Book getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getBorrowedOn() { return borrowedOn; }
    public LocalDate getDueOn() { return dueOn; }
    public boolean isActive() { return returnedOn == null; }

    void close(LocalDate date) {
        this.returnedOn = date;
    }

    /** Days late as of the given date (0 if on time). */
    public long daysOverdue(LocalDate asOf) {
        LocalDate end = returnedOn != null ? returnedOn : asOf;
        return Math.max(0, ChronoUnit.DAYS.between(dueOn, end));
    }
}
