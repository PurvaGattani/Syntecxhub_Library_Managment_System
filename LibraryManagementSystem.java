import java.util.List;
import java.util.Scanner;

/**
 * Interactive CLI entry point for the Library Management System.
 */
public class LibraryManagementSystem {
    private static final int EXIT_CHOICE = 5;

    private final LibraryCatalog catalog = new LibraryCatalog();

    public static void main(String[] args) {
        LibraryManagementSystem app = new LibraryManagementSystem();
        try (Scanner scanner = new Scanner(System.in)) {
            app.run(scanner);
        }
    }

    void run(Scanner scanner) {
        while (true) {
            printMenu();
            Integer choice = readInt(scanner, "Enter choice: ");
            if (choice == null) {
                System.out.println("\nInput stream closed. Exiting.");
                return;
            }

            switch (choice) {
                case 1 -> handleAddBook(scanner);
                case 2 -> handleViewBooks();
                case 3 -> handleSearchBooks(scanner);
                case 4 -> handleRemoveBook(scanner);
                case EXIT_CHOICE -> {
                    System.out.println("Thank You!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please enter a number from 1 to 5.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
        System.out.println("1. Add Book");
        System.out.println("2. View Books");
        System.out.println("3. Search Books");
        System.out.println("4. Remove Book");
        System.out.println("5. Exit");
    }

    private void handleAddBook(Scanner scanner) {
        Integer id = readPositiveInt(scanner, "Enter Book ID: ");
        if (id == null) {
            return;
        }
        String title = readNonBlankLine(scanner, "Enter Book Title: ");
        if (title == null) {
            return;
        }
        String author = readNonBlankLine(scanner, "Enter Author Name: ");
        if (author == null) {
            return;
        }

        try {
            catalog.addBook(id, title, author);
            System.out.println("Book Added Successfully!");
        } catch (IllegalArgumentException ex) {
            System.out.println("Could not add book: " + ex.getMessage());
        }
    }

    private void handleViewBooks() {
        if (catalog.isEmpty()) {
            System.out.println("No Books Available!");
            return;
        }
        printBooks(catalog.getAllBooks());
    }

    private void handleSearchBooks(Scanner scanner) {
        if (catalog.isEmpty()) {
            System.out.println("No Books Available to search.");
            return;
        }
        String query = readNonBlankLine(scanner, "Enter ID, Title, or Author to search: ");
        if (query == null) {
            return;
        }
        List<Book> matches = catalog.searchBooks(query);
        if (matches.isEmpty()) {
            System.out.println("No matching books found for \"" + query + "\".");
            return;
        }
        System.out.println("Found " + matches.size() + " matching book(s):");
        printBooks(matches);
    }

    private void handleRemoveBook(Scanner scanner) {
        if (catalog.isEmpty()) {
            System.out.println("No Books Available to remove.");
            return;
        }
        Integer id = readPositiveInt(scanner, "Enter Book ID to remove: ");
        if (id == null) {
            return;
        }
        if (catalog.removeBook(id)) {
            System.out.println("Book with ID " + id + " removed successfully.");
        } else {
            System.out.println("No book found with ID " + id + ".");
        }
    }

    private static void printBooks(List<Book> books) {
        for (Book book : books) {
            book.displayBook();
        }
    }

    private static Integer readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static Integer readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            Integer value = readInt(scanner, prompt);
            if (value == null) {
                return null;
            }
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a positive whole number.");
        }
    }

    private static String readNonBlankLine(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Input cannot be blank.");
        }
    }
}
