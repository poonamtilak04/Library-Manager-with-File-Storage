
package edvyro.library;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.time.format.DateTimeParseException;
public final class CsvStore {
    public static final String HEADER =
            "book_id,title,author,category,year,status,borrower_id,due_date";

    private CsvStore() {
    }

    public static LoadResult load(Path file) {
        List<Book> books = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<String> ids = new HashSet<>();

        if (!Files.exists(file)) {
            warnings.add("File not found: " + file);
            return new LoadResult(books, warnings);
        }

        List<String> lines;

        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            warnings.add("Could not read file: " + e.getMessage());
            return new LoadResult(books, warnings);
        }

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            try {
                String[] columns = line.split(",", -1);
                Book book = parseRow(columns);

                if (!ids.add(book.getId())) {
                    warnings.add("Line " + (i + 1)
                            + ": duplicate book ID " + book.getId());
                    continue;
                }

                books.add(book);

            }   catch (IllegalArgumentException | DateTimeParseException e) {
                warnings.add("Line " + (i + 1) + ": " + e.getMessage());
            }
        }

        return new LoadResult(books, warnings);
    }

    static Book parseRow(String[] c) {
        if (c.length != 8) {
            throw new IllegalArgumentException(
                    "expected 8 columns, found " + c.length);
        }

        String id = c[0].trim();
        String title = c[1].trim();
        String author = c[2].trim();
        String category = c[3].trim();

        if (id.isEmpty() || title.isEmpty() || author.isEmpty()
                || category.isEmpty()) {
            throw new IllegalArgumentException("required field is empty");
        }

        int year;

        try {
            year = Integer.parseInt(c[4].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid year");
        }

        Status status = Status.fromFile(c[5]);
        String borrower = c[6].trim();
        String date = c[7].trim();

        if (status == Status.BORROWED) {
            if (borrower.isEmpty() || date.isEmpty()) {
                throw new IllegalArgumentException(
                        "borrowed book needs borrower ID and due date");
            }

            LocalDate dueDate = LocalDate.parse(date);

            return new Book(id, title, author, category, year,
                    status, borrower, dueDate);
        }

        if (!borrower.isEmpty() || !date.isEmpty()) {
            throw new IllegalArgumentException(
                    "available book must not have borrower or due date");
        }

        return new Book(id, title, author, category, year,
                status, null, null);
    }

    public static void save(Path file, Collection<Book> books)
            throws IOException {

        List<String> lines = new ArrayList<>();
        lines.add(HEADER);

        for (Book book : books) {
            String borrower = book.getBorrowerId() == null
                    ? "" : book.getBorrowerId();

            String dueDate = book.getDueDate() == null
                    ? "" : book.getDueDate().toString();

            lines.add(String.join(",",
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCategory(),
                    String.valueOf(book.getYear()),
                    book.getStatus().toFile(),
                    borrower,
                    dueDate));
        }

        Path parent = file.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");

        Files.write(tmp, lines, StandardCharsets.UTF_8);

        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
