package library;

/** A title the library owns, with a number of physical copies. */
public class Book {
    private final String isbn;
    private final String title;
    private final String author;
    private final int totalCopies;

    public Book(String isbn, String title, String author, int totalCopies) {
        if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("ISBN is required");
        if (totalCopies < 1) throw new IllegalArgumentException("A book needs at least one copy");
        this.isbn = isbn.trim();
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getTotalCopies() { return totalCopies; }

    @Override
    public String toString() {
        return title + " by " + author + " [" + isbn + "]";
    }
}
