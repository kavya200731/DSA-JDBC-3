import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class EnrollmentDAO {
    public int enroll(int studentId, int courseId, BigDecimal amountPaid) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!studentExists(connection, studentId)) {
                    throw new SQLException("Student ID " + studentId + " does not exist.");
                }
                BigDecimal courseFee = getCourseFeeForUpdate(connection, courseId);
                if (amountPaid.signum() < 0 || amountPaid.compareTo(courseFee) > 0) {
                    throw new IllegalArgumentException("Amount paid must be between zero and course fee.");
                }
                String status = amountPaid.compareTo(courseFee) >= 0 ? "PAID" : "PENDING";
                int enrollmentId = insertEnrollment(
                        connection, studentId, courseId, amountPaid, status);
                connection.commit();
                return enrollmentId;
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    public ArrayList<EnrollmentSummary> findFeeSummaries() throws SQLException {
        ArrayList<EnrollmentSummary> summaries = new ArrayList<>();
        String sql = """
                SELECT e.enrollment_id, s.student_name, c.course_name, e.amount_paid,
                       GREATEST(c.course_fee - e.amount_paid, 0) AS pending_amount,
                       e.enrollment_status
                FROM enrollments e
                JOIN students s ON s.student_id = e.student_id
                JOIN courses c ON c.course_id = e.course_id
                ORDER BY e.enrollment_id
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                summaries.add(new EnrollmentSummary(results.getInt("enrollment_id"),
                        results.getString("student_name"), results.getString("course_name"),
                        results.getBigDecimal("amount_paid"),
                        results.getBigDecimal("pending_amount"),
                        results.getString("enrollment_status")));
            }
        }
        return summaries;
    }

    public ArrayList<StudentCourseSummary> findStudentCourses() throws SQLException {
        ArrayList<StudentCourseSummary> summaries = new ArrayList<>();
        String sql = """
                SELECT s.student_name, c.course_name
                FROM enrollments e
                JOIN students s ON s.student_id = e.student_id
                JOIN courses c ON c.course_id = e.course_id
                ORDER BY s.student_name, c.course_name
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                summaries.add(new StudentCourseSummary(
                        results.getString("student_name"), results.getString("course_name")));
            }
        }
        return summaries;
    }

    public ArrayList<CourseCollectionSummary> findCourseCollections() throws SQLException {
        ArrayList<CourseCollectionSummary> summaries = new ArrayList<>();
        String sql = """
                SELECT c.course_id, c.course_name,
                       COALESCE(SUM(e.amount_paid), 0) AS amount_collected
                FROM courses c
                LEFT JOIN enrollments e ON e.course_id = c.course_id
                GROUP BY c.course_id, c.course_name
                ORDER BY c.course_id
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                summaries.add(new CourseCollectionSummary(results.getInt("course_id"),
                        results.getString("course_name"),
                        results.getBigDecimal("amount_collected")));
            }
        }
        return summaries;
    }

    private boolean studentExists(Connection connection, int studentId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT student_id FROM students WHERE student_id = ? FOR UPDATE")) {
            statement.setInt(1, studentId);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    private BigDecimal getCourseFeeForUpdate(Connection connection, int courseId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT course_fee FROM courses WHERE course_id = ? FOR UPDATE")) {
            statement.setInt(1, courseId);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    throw new SQLException("Course ID " + courseId + " does not exist.");
                }
                return results.getBigDecimal("course_fee");
            }
        }
    }

    private int insertEnrollment(Connection connection, int studentId, int courseId,
                                 BigDecimal amountPaid, String status) throws SQLException {
        String sql = """
                INSERT INTO enrollments (student_id, course_id, amount_paid, enrollment_status)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, studentId);
            statement.setInt(2, courseId);
            statement.setBigDecimal(3, amountPaid);
            statement.setString(4, status);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Enrollment inserted, but no generated ID was returned.");
                }
                return keys.getInt(1);
            }
        }
    }
}
