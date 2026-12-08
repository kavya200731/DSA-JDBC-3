import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;

public class CourseDAO {
    public Course insert(String name, java.math.BigDecimal fee, int duration) throws SQLException {
        String sql = "INSERT INTO courses (course_name, course_fee, duration) VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setBigDecimal(2, fee);
            statement.setInt(3, duration);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Course inserted, but no generated ID was returned.");
                }
                return new Course(keys.getInt(1), name, fee, duration);
            }
        }
    }

    public HashMap<Integer, Course> findAll() throws SQLException {
        HashMap<Integer, Course> courses = new HashMap<>();
        String sql = """
                SELECT course_id, course_name, course_fee, duration
                FROM courses ORDER BY course_id
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                Course course = new Course(results.getInt("course_id"),
                        results.getString("course_name"), results.getBigDecimal("course_fee"),
                        results.getInt("duration"));
                courses.put(course.getCourseId(), course);
            }
        }
        return courses;
    }
}
