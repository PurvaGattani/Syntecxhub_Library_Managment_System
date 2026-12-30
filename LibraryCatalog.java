import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Manages the in-memory catalog of books with validation, search, and removal operations.
 */
public class LibraryCatalog {
    private final List<Book> books = new ArrayList<>();

    /**
     * Adds a new book after verifying that its ID is unique.
     *
     * @param id     positive unique book identifier
     * @param title  non-blank book title
     * @param author non-blank author name
     * @return the newly created {@link Book}
     * @throws IllegalArgumentException if any field is invalid or the ID already exists
     */
    public Book addBook(int id, String title, String author) {
        Book book = new Book(id, title, author);
        if (findById(book.getId()).isPresent()) {
            throw new IllegalArgumentException("A book with ID " + book.getId() + " already exists.");
        }
        books.add(book);
        return book;
    }

    /**
     * Returns an unmodifiable view of all books in insertion order.
     */
    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    /**
     * Finds a book by its exact positive ID.
     */
    public Optional<Book> findById(int id) {
        for (Book book : books) {
            if (book.getId() == id) {
                return Optional.of(book);
            }
        }
        return Optional.empty();
    }

    /**
     * Searches books by case-insensitive substring match on title or author,
     * or by exact numeric ID match.
     */
    public List<Book> searchBooks(String query) {
        if (query == null) {
            return Collections.emptyList();
        }
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return Collections.emptyList();
        }

        List<Book> matches = new ArrayList<>();
        for (Book book : books) {
            boolean matchesText = book.getTitle().toLowerCase(Locale.ROOT).contains(normalized)
                    || book.getAuthor().toLowerCase(Locale.ROOT).contains(normalized);
            boolean matchesId = String.valueOf(book.getId()).equals(normalized);
            if (matchesText || matchesId) {
                matches.add(book);
            }
        }
        return matches;
    }

    /**
     * Removes the book with the given ID if present.
     *
     * @return {@code true} if a matching book was removed, {@code false} otherwise
     */
    public boolean removeBook(int id) {
        Iterator<Book> iterator = books.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId() == id) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    public int size() {
        return books.size();
    }

    public boolean isEmpty() {
        return books.isEmpty();
    }
}
