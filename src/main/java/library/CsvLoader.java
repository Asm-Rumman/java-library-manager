package library;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Reads books from a simple CSV: isbn,title,author,copies (first line is a header). No quoted commas. */
public class CsvLoader {
    public static int loadBooks(Library library, Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        int count = 0;
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] p = line.split(",");
            if (p.length != 4) throw new IllegalArgumentException("Line " + (i + 1) + ": expected 4 columns");
            library.addBook(new Book(p[0], p[1].trim(), p[2].trim(), Integer.parseInt(p[3].trim())));
            count++;
        }
        return count;
    }
}
