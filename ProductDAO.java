import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

public class ProductDAO {
    public HashMap<Integer, Product> findAll() throws SQLException {
        HashMap<Integer, Product> products = new HashMap<>();
        String sql = """
                SELECT product_id, product_name, category, quantity, price
                FROM products
                """;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                Product product = new Product(results.getInt("product_id"),
                        results.getString("product_name"), results.getString("category"),
                        results.getInt("quantity"), results.getBigDecimal("price"));
                products.put(product.getProductId(), product);
            }
        }
        return products;
    }

    public boolean updateQuantity(int productId, int quantity) throws SQLException {
        String sql = "UPDATE products SET quantity = ? WHERE product_id = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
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
