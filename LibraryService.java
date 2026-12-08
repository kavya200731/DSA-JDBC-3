import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

public class LibraryService {
    private final LibraryDAO libraryDAO;
    private final ArrayList<Book> books = new ArrayList<>();
    private final HashSet<String> authors = new HashSet<>();
    private final HashMap<Integer, Book> booksById = new HashMap<>();

    public LibraryService(LibraryDAO libraryDAO) {
        this.libraryDAO = libraryDAO;
    }

    public void refresh() throws SQLException {
        books.clear();
        books.addAll(libraryDAO.findAll());
        rebuildIndexes();
    }

    public List<Book> getBooks() {
        return new ArrayList<>(books);
    }

    public HashSet<String> getAuthors() {
        return new HashSet<>(authors);
    }

    public Optional<Book> findById(int bookId) {
        return Optional.ofNullable(booksById.get(bookId));
    }

    public List<Book> findByAuthor(String author) {
        return books.stream()
                .filter(book -> book.getAuthor().equalsIgnoreCase(author))
                .toList();
    }

    public void addBook(Book book) throws SQLException {
        if (book.getBookId() <= 0 || book.getTitle().isBlank() || book.getAuthor().isBlank()) {
            throw new IllegalArgumentException("Enter a positive ID, title, and author.");
        }
        libraryDAO.insert(book);
        books.add(book);
        booksById.put(book.getBookId(), book);
        authors.add(book.getAuthor());
    }

    public boolean updateAvailability(int bookId, boolean available) throws SQLException {
        Book book = booksById.get(bookId);
        if (book == null || !libraryDAO.updateAvailability(bookId, available)) {
            return false;
        }
        book.setAvailable(available);
        return true;
    }

    public boolean removeBook(int bookId) throws SQLException {
        if (!libraryDAO.delete(bookId)) {
            return false;
        }
        Book removed = booksById.remove(bookId);
        books.remove(removed);
        rebuildIndexes();
        return true;
    }

    private void rebuildIndexes() {
        authors.clear();
        booksById.clear();
        for (Book book : books) {
            authors.add(book.getAuthor());
            booksById.put(book.getBookId(), book);
        }
    }
}
