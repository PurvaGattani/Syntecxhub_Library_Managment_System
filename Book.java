import java.util.Objects;

/**
 * Immutable representation of a library book with validated metadata.
 */
public class Book {
    private final int id;
    private final String title;
    private final String author;

    /**
     * Creates a validated Book instance.
     *
     * @param id     positive unique book identifier
     * @param title  non-blank book title
     * @param author non-blank author name
     */
    public Book(int id, String title, String author) {
        if (id <= 0) {
            throw new IllegalArgumentException("Book ID must be a positive integer.");
        }
        String normalizedTitle = requireNonBlank(title, "Book title");
        String normalizedAuthor = requireNonBlank(author, "Author name");

        this.id = id;
        this.title = normalizedTitle;
        this.author = normalizedAuthor;
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public void displayBook() {
        System.out.println("ID: " + id);
        System.out.println("Title: " + title);
        System.out.println("Author: " + author);
        System.out.println("-------------------");
    }

    @Override
    public String toString() {
        return "Book{id=" + id + ", title='" + title + "', author='" + author + "'}";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Book other)) {
            return false;
        }
        return id == other.id
                && Objects.equals(title, other.title)
                && Objects.equals(author, other.author);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, author);
    }
}
