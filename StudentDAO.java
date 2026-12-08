import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Optional;

public class StudentDAO {
    public Student insert(String name, String email, String phone, String department)
            throws SQLException {
        String sql = """
                INSERT INTO students (student_name, email, phone, department)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, phone);
            statement.setString(4, department);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Student inserted, but no generated ID was returned.");
                }
                return new Student(keys.getInt(1), name, email, phone, department);
            }
        }
    }

    public ArrayList<Student> findAll() throws SQLException {
        ArrayList<Student> students = new ArrayList<>();
        String sql = """
                SELECT student_id, student_name, email, phone, department
                FROM students ORDER BY student_id
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                students.add(mapStudent(results));
            }
        }
        return students;
    }

    public Optional<Student> findById(int studentId) throws SQLException {
        String sql = """
                SELECT student_id, student_name, email, phone, department
                FROM students WHERE student_id = ?
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? Optional.of(mapStudent(results)) : Optional.empty();
            }
        }
    }

    public boolean update(Student student) throws SQLException {
        String sql = """
                UPDATE students
                SET student_name = ?, email = ?, phone = ?, department = ?
                WHERE student_id = ?
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getStudentName());
            statement.setString(2, student.getEmail());
            statement.setString(3, student.getPhone());
            statement.setString(4, student.getDepartment());
            statement.setInt(5, student.getStudentId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int studentId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM students WHERE student_id = ?")) {
            statement.setInt(1, studentId);
            return statement.executeUpdate() == 1;
        }
    }

    private Student mapStudent(ResultSet results) throws SQLException {
        return new Student(results.getInt("student_id"), results.getString("student_name"),
                results.getString("email"), results.getString("phone"),
                results.getString("department"));
    }
}
