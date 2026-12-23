package library;

/** Thrown when a library rule is broken (unknown book, no copies left, loan limit reached...). */
public class LibraryException extends RuntimeException {
    public LibraryException(String message) {
        super(message);
    }
}
