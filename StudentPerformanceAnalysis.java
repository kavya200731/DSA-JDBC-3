import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StudentPerformanceAnalysis {
    public static void main(String[] args) {
        try (Connection connection = openConnection()) {
            showOverallStatistics(connection);
            showAboveAverageStudents(connection);
            showDepartmentCounts(connection);
            showDepartmentAverages(connection);
        } catch (SQLException e) {
            System.err.println("Database operation failed: " + e.getMessage());
        }
    }

    private static void showOverallStatistics(Connection connection) throws SQLException {
        String sql = """
                SELECT COUNT(*) AS student_count, AVG(marks) AS average_marks,
                       MAX(marks) AS highest_marks, MIN(marks) AS lowest_marks
                FROM students
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            if (results.next()) {
                System.out.println("Total students: " + results.getLong("student_count"));
                System.out.println("Average marks: " + results.getBigDecimal("average_marks"));
                System.out.println("Highest marks: " + results.getBigDecimal("highest_marks"));
                System.out.println("Lowest marks: " + results.getBigDecimal("lowest_marks"));
            }
        }
    }

    private static void showAboveAverageStudents(Connection connection) throws SQLException {
        System.out.println("\nStudents scoring above average:");
        String sql = """
                SELECT student_id, name, department, marks
                FROM students
                WHERE marks > (SELECT AVG(marks) FROM students)
                ORDER BY marks DESC
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                System.out.printf("%d | %s | %s | %s%n",
                        results.getInt("student_id"),
                        results.getString("name"),
                        results.getString("department"),
                        results.getBigDecimal("marks"));
            }
        }
    }

    private static void showDepartmentCounts(Connection connection) throws SQLException {
        System.out.println("\nDepartment-wise student count:");
        String sql = """
                SELECT department, COUNT(*) AS student_count
                FROM students GROUP BY department ORDER BY department
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                System.out.printf("%s | %d%n",
                        results.getString("department"),
                        results.getLong("student_count"));
            }
        }
    }

    private static void showDepartmentAverages(Connection connection) throws SQLException {
        System.out.println("\nDepartment-wise average marks:");
        String sql = """
                SELECT department, AVG(marks) AS average_marks
                FROM students GROUP BY department ORDER BY department
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                System.out.printf("%s | %s%n",
                        results.getString("department"),
                        results.getBigDecimal("average_marks"));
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
}
