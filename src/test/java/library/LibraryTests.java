package library;

import java.time.LocalDate;

/** Dependency-free test runner: java -cp out library.LibraryTests (exit code 1 if anything fails). */
public class LibraryTests {
    private static int passed = 0;
    private static int failed = 0;
    private static final LocalDate DAY = LocalDate.of(2026, 1, 10);

    public static void main(String[] args) {
        run("borrow sets due date and reduces copies", () -> {
            Library lib = fresh();
            Loan loan = lib.borrow("M1", "111", DAY);
            check(loan.getDueOn().equals(DAY.plusDays(14)), "due date");
            check(lib.availableCopies("111") == 1, "copies left");
        });
        run("no copies left", () -> {
            Library lib = fresh();
            lib.borrow("M1", "222", DAY);
            expectError(() -> lib.borrow("M2", "222", DAY), "No copies");
        });
        run("same book twice is refused", () -> {
            Library lib = fresh();
            lib.borrow("M1", "111", DAY);
            expectError(() -> lib.borrow("M1", "111", DAY), "already has this book");
        });
        run("loan limit of three", () -> {
            Library lib = fresh();
            lib.addBook(new Book("333", "C", "X", 1));
            lib.addBook(new Book("444", "D", "X", 1));
            lib.borrow("M1", "111", DAY);
            lib.borrow("M1", "222", DAY);
            lib.borrow("M1", "333", DAY);
            expectError(() -> lib.borrow("M1", "444", DAY), "already has 3");
        });
        run("return on time costs nothing", () -> {
            Library lib = fresh();
            lib.borrow("M1", "111", DAY);
            check(lib.giveBack("M1", "111", DAY.plusDays(14)) == 0, "no fine on due date");
            check(lib.availableCopies("111") == 2, "copy is back");
        });
        run("late return is fined per day", () -> {
            Library lib = fresh();
            lib.borrow("M1", "111", DAY);
            check(lib.giveBack("M1", "111", DAY.plusDays(17)) == 3 * Library.FINE_PER_DAY, "3 days late");
        });
        run("overdue member cannot borrow", () -> {
            Library lib = fresh();
            lib.borrow("M1", "111", DAY);
            expectError(() -> lib.borrow("M1", "222", DAY.plusDays(20)), "overdue");
        });
        run("overdue list", () -> {
            Library lib = fresh();
            lib.borrow("M1", "111", DAY);
            check(lib.overdueLoans(DAY.plusDays(14)).isEmpty(), "not late on due date");
            check(lib.overdueLoans(DAY.plusDays(15)).size() == 1, "late next day");
        });
        run("returning a book you do not have", () -> {
            Library lib = fresh();
            expectError(() -> lib.giveBack("M1", "111", DAY), "No active loan");
        });
        run("unknown ids and duplicates", () -> {
            Library lib = fresh();
            expectError(() -> lib.borrow("NOPE", "111", DAY), "Unknown member");
            expectError(() -> lib.borrow("M1", "000", DAY), "Unknown book");
            expectError(() -> lib.addBook(new Book("111", "Dup", "X", 1)), "already exists");
        });
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static Library fresh() {
        Library lib = new Library();
        lib.addBook(new Book("111", "Book A", "Author", 2));
        lib.addBook(new Book("222", "Book B", "Author", 1));
        lib.addMember(new Member("M1", "One"));
        lib.addMember(new Member("M2", "Two"));
        return lib;
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL  " + name + " -> " + t.getMessage());
        }
    }

    private static void check(boolean condition, String what) {
        if (!condition) throw new AssertionError(what);
    }

    private static void expectError(Runnable action, String contains) {
        try {
            action.run();
        } catch (LibraryException e) {
            if (!e.getMessage().contains(contains)) throw new AssertionError("wrong message: " + e.getMessage());
            return;
        }
        throw new AssertionError("expected a LibraryException containing: " + contains);
    }
}
