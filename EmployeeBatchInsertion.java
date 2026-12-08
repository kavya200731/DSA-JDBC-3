import java.math.BigDecimal;
import java.sql.BatchUpdateException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class EmployeeBatchInsertion {
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            int count = readInt("Number of employees to insert (minimum 10): ");
            if (count < 10) {
                throw new IllegalArgumentException("Enter details for at least 10 employees.");
            }

            try (Connection connection = openConnection();
                 PreparedStatement statement = connection.prepareStatement("""
                         INSERT INTO employees (employee_id, name, department, salary)
                         VALUES (?, ?, ?, ?)
                         """)) {
                for (int i = 1; i <= count; i++) {
                    System.out.println("\nEmployee " + i + ":");
                    statement.setInt(1, readInt("Employee ID: "));
                    statement.setString(2, prompt("Name: "));
                    statement.setString(3, prompt("Department: "));
                    statement.setBigDecimal(4, readPositiveAmount("Salary: "));
                    statement.addBatch();
                }

                try {
                    int[] results = statement.executeBatch();
                    System.out.printf("Successfully processed %d of %d employee records.%n",
                            countSuccessful(results), count);
                } catch (BatchUpdateException e) {
                    System.err.printf("Batch failed: %s%nSuccessfully processed: %d of %d "
                                    + "(based on driver update counts).%n",
                            e.getMessage(), countSuccessful(e.getUpdateCounts()), count);
                }
            }
        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Operation failed: " + e.getMessage());
        }
    }

    private static int countSuccessful(int[] updateCounts) {
        int successful = 0;
        for (int updateCount : updateCounts) {
            if (updateCount >= 0 || updateCount == Statement.SUCCESS_NO_INFO) {
                successful++;
            }
        }
        return successful;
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

    private static BigDecimal readPositiveAmount(String message) {
        String value = prompt(message);
        try {
            BigDecimal amount = new BigDecimal(value);
            if (amount.signum() <= 0) {
                throw new IllegalArgumentException("Salary must be greater than zero.");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid amount: " + value, e);
        }
    }
}
