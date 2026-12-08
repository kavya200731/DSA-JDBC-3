import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        LibraryService service = new LibraryService(new LibraryDAO());
        try {
            service.refresh();
            while (true) {
                System.out.println("""
                        \nLibrary Management
                        1. Display all books
                        2. Display unique authors
                        3. Search book by ID
                        4. Filter books by author
                        5. Insert book
                        6. Update book availability
                        7. Remove book
                        0. Exit
                        """);
                try {
                    switch (prompt("Choose: ")) {
                        case "1" -> service.getBooks().forEach(System.out::println);
                        case "2" -> service.getAuthors().forEach(System.out::println);
                        case "3" -> service.findById(readInt("Book ID: "))
                                .ifPresentOrElse(System.out::println,
                                        () -> System.out.println("Book not found."));
                        case "4" -> service.findByAuthor(prompt("Author: "))
                                .forEach(System.out::println);
                        case "5" -> insertBook(service);
                        case "6" -> updateAvailability(service);
                        case "7" -> {
                            boolean removed = service.removeBook(readInt("Book ID: "));
                            System.out.println(removed ? "Book deleted from database and collections."
                                    : "Book not found; no changes made.");
                        }
                        case "0" -> {
                            return;
                        }
                        default -> System.out.println("Invalid option.");
                    }
                } catch (IllegalArgumentException e) {
                    System.err.println("Invalid input: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not load library records: " + e.getMessage());
        }
    }

    private static void insertBook(LibraryService service) throws SQLException {
        int id = readInt("Book ID: ");
        String title = prompt("Title: ");
        String author = prompt("Author: ");
        service.addBook(new Book(id, title, author, true));
        System.out.println("Book inserted and collections synchronized.");
    }

    private static void updateAvailability(LibraryService service) throws SQLException {
        int id = readInt("Book ID: ");
        String value = prompt("Available? (true/false): ");
        if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException("Enter true or false.");
        }
        boolean available = Boolean.parseBoolean(value);
        boolean updated = service.updateAvailability(id, available);
        System.out.println(updated ? "Database and collection updated."
                : "Book not found; no changes made.");
    }

    private static String prompt(String message) {
        System.out.print(message);
        return INPUT.nextLine().trim();
    }

    private static int readInt(String message) {
        return Integer.parseInt(prompt(message));
    }
}
