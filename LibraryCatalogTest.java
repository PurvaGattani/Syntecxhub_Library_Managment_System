import java.util.List;

public class LibraryCatalogTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void assertTrue(boolean condition, String message) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.err.println("FAIL: " + message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected == actual) {
            passed++;
        } else {
            failed++;
            System.err.println("FAIL: " + message + " (expected " + expected + ", got " + actual + ")");
        }
    }

    private static void assertEquals(String expected, String actual, String message) {
        if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
            passed++;
        } else {
            failed++;
            System.err.println("FAIL: " + message + " (expected \"" + expected + "\", got \"" + actual + "\")");
        }
    }

    private static void assertThrowsIllegalArgument(Runnable action, String message) {
        boolean thrown = false;
        try {
            action.run();
        } catch (IllegalArgumentException ex) {
            thrown = true;
        }
        assertTrue(thrown, message);
    }

    private static void testBookValidationAndTrimming() {
        Book book = new Book(101, "  Clean Code  ", "  Robert C. Martin  ");
        assertEquals(101, book.getId(), "book ID should be preserved");
        assertEquals("Clean Code", book.getTitle(), "book title should be trimmed");
        assertEquals("Robert C. Martin", book.getAuthor(), "author name should be trimmed");

        assertThrowsIllegalArgument(() -> new Book(0, "Title", "Author"), "zero ID should be rejected");
        assertThrowsIllegalArgument(() -> new Book(-5, "Title", "Author"), "negative ID should be rejected");
        assertThrowsIllegalArgument(() -> new Book(1, "   ", "Author"), "blank title should be rejected");
        assertThrowsIllegalArgument(() -> new Book(1, null, "Author"), "null title should be rejected");
        assertThrowsIllegalArgument(() -> new Book(1, "Title", "   "), "blank author should be rejected");
        assertThrowsIllegalArgument(() -> new Book(1, "Title", null), "null author should be rejected");
    }

    private static void testAddAndDuplicateIdRejection() {
        LibraryCatalog catalog = new LibraryCatalog();
        assertTrue(catalog.isEmpty(), "new catalog should be empty");

        catalog.addBook(1, "Effective Java", "Joshua Bloch");
        catalog.addBook(2, "Head First Java", "Kathy Sierra");
        assertEquals(2, catalog.size(), "catalog should contain 2 books");

        assertThrowsIllegalArgument(
                () -> catalog.addBook(1, "Duplicate ID Book", "Someone"),
                "duplicate book ID should be rejected");
        assertEquals(2, catalog.size(), "duplicate rejection must not alter catalog size");

        boolean unmodifiable = false;
        try {
            catalog.getAllBooks().add(new Book(3, "Temp", "Author"));
        } catch (UnsupportedOperationException ex) {
            unmodifiable = true;
        }
        assertTrue(unmodifiable, "getAllBooks should return an unmodifiable list");
    }

    private static void testFindAndSearchBooks() {
        LibraryCatalog catalog = new LibraryCatalog();
        catalog.addBook(10, "Clean Architecture", "Robert C. Martin");
        catalog.addBook(101, "Design Patterns", "Erich Gamma");
        catalog.addBook(102, "Java Concurrency in Practice", "Brian Goetz");

        assertTrue(catalog.findById(101).isPresent(), "findById should locate existing book");
        assertFalse(catalog.findById(999).isPresent(), "findById should return empty for missing book");

        List<Book> byTitle = catalog.searchBooks("clean");
        assertEquals(1, byTitle.size(), "case-insensitive title search should find 1 book");
        assertEquals(10, byTitle.get(0).getId(), "title search should match Clean Architecture");

        List<Book> byAuthor = catalog.searchBooks("GOETZ");
        assertEquals(1, byAuthor.size(), "case-insensitive author search should find 1 book");
        assertEquals(102, byAuthor.get(0).getId(), "author search should match Brian Goetz");

        List<Book> byExactId = catalog.searchBooks("10");
        assertEquals(1, byExactId.size(), "ID search '10' should match only exact ID 10");
        assertEquals(10, byExactId.get(0).getId(), "ID search should return book 10");

        assertTrue(catalog.searchBooks("   ").isEmpty(), "blank search query should return empty list");
        assertTrue(catalog.searchBooks(null).isEmpty(), "null search query should return empty list");
        assertTrue(catalog.searchBooks("nonexistent").isEmpty(), "unmatched query should return empty list");
    }

    private static void testRemoveBook() {
        LibraryCatalog catalog = new LibraryCatalog();
        catalog.addBook(1, "Refactoring", "Martin Fowler");
        catalog.addBook(2, "Domain-Driven Design", "Eric Evans");

        assertTrue(catalog.removeBook(1), "removing existing book should return true");
        assertEquals(1, catalog.size(), "size should decrement after removal");
        assertFalse(catalog.findById(1).isPresent(), "removed book should no longer be found");
        assertTrue(catalog.searchBooks("Refactoring").isEmpty(), "removed book should not appear in search");

        assertFalse(catalog.removeBook(1), "removing already-removed ID should return false");
        assertFalse(catalog.removeBook(999), "removing non-existent ID should return false");
        assertEquals(1, catalog.size(), "failed removals must not alter size");
    }

    public static void main(String[] args) {
        testBookValidationAndTrimming();
        testAddAndDuplicateIdRejection();
        testFindAndSearchBooks();
        testRemoveBook();

        System.out.println("LibraryCatalogTest results: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
