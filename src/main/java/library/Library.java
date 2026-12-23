package library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The rules: catalogue, members, borrowing, returning and fines. */
public class Library {
    public static final int LOAN_DAYS = 14;
    public static final int MAX_LOANS_PER_MEMBER = 3;
    public static final int FINE_PER_DAY = 5;

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final List<Loan> loans = new ArrayList<>();

    public void addBook(Book book) {
        if (books.containsKey(book.getIsbn())) throw new LibraryException("Book already exists: " + book.getIsbn());
        books.put(book.getIsbn(), book);
    }

    public void addMember(Member member) {
        if (members.containsKey(member.getId())) throw new LibraryException("Member already exists: " + member.getId());
        members.put(member.getId(), member);
    }

    public List<Book> getBooks() { return new ArrayList<>(books.values()); }
    public List<Member> getMembers() { return new ArrayList<>(members.values()); }

    public int availableCopies(String isbn) {
        Book book = requireBook(isbn);
        return book.getTotalCopies() - (int) loans.stream().filter(l -> l.isActive() && l.getBook() == book).count();
    }

    public List<Loan> activeLoansOf(String memberId) {
        Member member = requireMember(memberId);
        List<Loan> result = new ArrayList<>();
        for (Loan l : loans) if (l.isActive() && l.getMember() == member) result.add(l);
        return result;
    }

    public Loan borrow(String memberId, String isbn, LocalDate today) {
        Member member = requireMember(memberId);
        Book book = requireBook(isbn);
        List<Loan> mine = activeLoansOf(memberId);
        if (mine.size() >= MAX_LOANS_PER_MEMBER) throw new LibraryException(member.getName() + " already has " + MAX_LOANS_PER_MEMBER + " books");
        for (Loan l : mine) if (l.getBook() == book) throw new LibraryException(member.getName() + " already has this book");
        for (Loan l : mine) if (l.daysOverdue(today) > 0) throw new LibraryException(member.getName() + " has an overdue book and must return it first");
        if (availableCopies(isbn) == 0) throw new LibraryException("No copies left of " + book.getTitle());
        Loan loan = new Loan(book, member, today, LOAN_DAYS);
        loans.add(loan);
        return loan;
    }

    /** Returns the book and gives back the fine to pay (0 if on time). */
    public int giveBack(String memberId, String isbn, LocalDate today) {
        requireMember(memberId);
        Book book = requireBook(isbn);
        for (Loan l : activeLoansOf(memberId)) {
            if (l.getBook() == book) {
                l.close(today);
                return (int) l.daysOverdue(today) * FINE_PER_DAY;
            }
        }
        throw new LibraryException("No active loan of " + book.getTitle() + " for member " + memberId);
    }

    public List<Loan> overdueLoans(LocalDate today) {
        List<Loan> result = new ArrayList<>();
        for (Loan l : loans) if (l.isActive() && l.daysOverdue(today) > 0) result.add(l);
        return result;
    }

    private Book requireBook(String isbn) {
        Book book = books.get(isbn);
        if (book == null) throw new LibraryException("Unknown book: " + isbn);
        return book;
    }

    private Member requireMember(String id) {
        Member member = members.get(id);
        if (member == null) throw new LibraryException("Unknown member: " + id);
        return member;
    }
}
