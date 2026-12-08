import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class ProductInventoryAnalysis {
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        try (Connection connection = openConnection()) {
            System.out.println("Products with quantity below 10:");
            printProducts(connection, """
                    SELECT product_id, product_name, category, quantity, price
                    FROM products WHERE quantity < ?
                    """, 10);

            String inventorySql =
                    "SELECT COALESCE(SUM(quantity * price), 0) AS inventory_value FROM products";
            try (PreparedStatement statement = connection.prepareStatement(inventorySql);
                 ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    System.out.println("\nTotal inventory value: ₹"
                            + results.getBigDecimal("inventory_value"));
                }
            }

            String category = prompt("Enter category: ");
            System.out.println("\nProducts in " + category + ":");
            printProducts(connection, """
                    SELECT product_id, product_name, category, quantity, price
                    FROM products WHERE category = ?
                    """, category);

            System.out.println("\nMost expensive product(s):");
            printProducts(connection, """
                    SELECT product_id, product_name, category, quantity, price
                    FROM products
                    WHERE price = (SELECT MAX(price) FROM products)
                    """);

            System.out.println("\nProducts sorted by price (ascending):");
            printProducts(connection, """
                    SELECT product_id, product_name, category, quantity, price
                    FROM products ORDER BY price ASC
                    """);

            int productId = readInt("Product ID receiving new stock: ");
            int receivedQuantity = readInt("Quantity received: ");
            if (receivedQuantity <= 0) {
                throw new IllegalArgumentException("Received quantity must be greater than zero.");
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE products SET quantity = quantity + ? WHERE product_id = ?")) {
                statement.setInt(1, receivedQuantity);
                statement.setInt(2, productId);
                int updated = statement.executeUpdate();
                if (updated == 1) {
                    System.out.println("Stock updated successfully.");
                } else {
                    System.out.println("No product found with ID " + productId + ".");
                }
            }
        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Operation failed: " + e.getMessage());
        }
    }

    private static void printProducts(Connection connection, String sql, Object... parameters)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    System.out.printf("%d | %s | %s | quantity: %d | ₹%s%n",
                            results.getInt("product_id"),
                            results.getString("product_name"),
                            results.getString("category"),
                            results.getInt("quantity"),
                            results.getBigDecimal("price"));
                }
            }
        }
    }

    private static Connection openConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        if (url == null || url.isBlank()) {
            throw new SQLException("Set DB_URL to the JDBC connection URL.");
        }
        return DriverManager.getConnection(url,
                System.getenv().getOrDefault("DB_USER", ""),
                System.getenv().getOrDefault("DB_PASSWORD", ""));
    }

    private static String prompt(String message) {
        System.out.print(message);
        return INPUT.nextLine().trim();
    }

    private static int readInt(String message) {
        String value = prompt(message);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid whole number: " + value, e);
        }
    }
}
