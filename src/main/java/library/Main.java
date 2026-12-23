package library;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Scanner;

/** Small console menu. Run: java -cp out library.Main [books.csv] */
public class Main {
    public static void main(String[] args) throws Exception {
        Library library = new Library();
        Path csv = Path.of(args.length > 0 ? args[0] : "sample/books.csv");
        System.out.println("Loaded " + CsvLoader.loadBooks(library, csv) + " books from " + csv);
        library.addMember(new Member("M1", "Demo Member One"));
        library.addMember(new Member("M2", "Demo Member Two"));

        Scanner in = new Scanner(System.in);
        LocalDate today = LocalDate.now();
        while (true) {
            System.out.println("\n1) List books  2) Borrow  3) Return  4) Overdue  5) Jump ahead N days  0) Quit   (today: " + today + ")");
            System.out.print("> ");
            if (!in.hasNextLine()) return;
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        for (Book b : library.getBooks())
                            System.out.println(b + " - available " + library.availableCopies(b.getIsbn()) + "/" + b.getTotalCopies());
                    }
                    case "2" -> {
                        String m = ask(in, "Member id (M1/M2): ");
                        String isbn = ask(in, "ISBN: ");
                        Loan loan = library.borrow(m, isbn, today);
                        System.out.println("Borrowed. Due on " + loan.getDueOn());
                    }
                    case "3" -> {
                        String m = ask(in, "Member id: ");
                        String isbn = ask(in, "ISBN: ");
                        int fine = library.giveBack(m, isbn, today);
                        System.out.println(fine == 0 ? "Returned on time." : "Returned late. Fine: " + fine);
                    }
                    case "4" -> {
                        var late = library.overdueLoans(today);
                        if (late.isEmpty()) System.out.println("Nothing overdue.");
                        for (Loan l : late)
                            System.out.println(l.getBook().getTitle() + " - " + l.getMember().getName() + " - " + l.daysOverdue(today) + " days late");
                    }
                    case "5" -> today = today.plusDays(Integer.parseInt(ask(in, "Days: ")));
                    case "0" -> { return; }
                    default -> System.out.println("Unknown choice.");
                }
            } catch (LibraryException | NumberFormatException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }
}
