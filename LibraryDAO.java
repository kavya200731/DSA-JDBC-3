import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class LibraryDAO {
    public ArrayList<Book> findAll() throws SQLException {
        ArrayList<Book> books = new ArrayList<>();
        String sql = "SELECT book_id, title, author, available FROM books ORDER BY book_id";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                books.add(new Book(results.getInt("book_id"), results.getString("title"),
                        results.getString("author"), results.getBoolean("available")));
            }
        }
        return books;
    }

    public void insert(Book book) throws SQLException {
        String sql = """
                INSERT INTO books (book_id, title, author, available)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, book.getBookId());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setBoolean(4, book.isAvailable());
            statement.executeUpdate();
        }
    }

    public boolean updateAvailability(int bookId, boolean available) throws SQLException {
        String sql = "UPDATE books SET available = ? WHERE book_id = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, available);
            statement.setInt(2, bookId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int bookId) throws SQLException {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM books WHERE book_id = ?")) {
            statement.setInt(1, bookId);
            return statement.executeUpdate() == 1;
        }
    }

    private Connection openConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        if (url == null || url.isBlank()) {
            throw new SQLException("Set DB_URL to the MySQL JDBC connection URL.");
        }
        return DriverManager.getConnection(url,
                System.getenv().getOrDefault("DB_USER", ""),
                System.getenv().getOrDefault("DB_PASSWORD", ""));
    }
}
