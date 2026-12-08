import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class EmployeeDepartmentFiltering {
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        try (Connection connection = openConnection()) {
            String department = prompt("Enter department: ");
            System.out.println("\nEmployees in " + department + ":");
            printEmployees(connection, """
                    SELECT employee_id, name, department, salary
                    FROM employees WHERE department = ?
                    """, department);

            System.out.println("\nEmployees earning above ₹40,000:");
            printEmployees(connection, """
                    SELECT employee_id, name, department, salary
                    FROM employees WHERE salary > ?
                    """, new BigDecimal("40000"));

            System.out.println("\nEmployees earning between ₹30,000 and ₹60,000:");
            printEmployees(connection, """
                    SELECT employee_id, name, department, salary
                    FROM employees WHERE salary BETWEEN ? AND ?
                    """, new BigDecimal("30000"), new BigDecimal("60000"));

            System.out.println("\nEmployees sorted by salary (ascending):");
            printEmployees(connection, """
                    SELECT employee_id, name, department, salary
                    FROM employees ORDER BY salary ASC
                    """);

            System.out.println("\nTop 5 highest-paid employees:");
            printEmployees(connection, """
                    SELECT employee_id, name, department, salary
                    FROM employees ORDER BY salary DESC LIMIT 5
                    """);
        } catch (SQLException e) {
            System.err.println("Database operation failed: " + e.getMessage());
        }
    }

    private static void printEmployees(Connection connection, String sql, Object... parameters)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    System.out.printf("%d | %s | %s | ₹%s%n",
                            results.getInt("employee_id"),
                            results.getString("name"),
                            results.getString("department"),
                            results.getBigDecimal("salary"));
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
}
