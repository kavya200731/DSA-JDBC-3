import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmployeeDAO {
    public void insert(Employee employee) throws SQLException {
        String sql = """
                INSERT INTO employees (employee_id, name, department, salary)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employee.getEmployeeId());
            statement.setString(2, employee.getName());
            statement.setString(3, employee.getDepartment());
            statement.setBigDecimal(4, employee.getSalary());
            statement.executeUpdate();
        }
    }

    public List<Employee> findAll() throws SQLException {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT employee_id, name, department, salary FROM employees ORDER BY employee_id";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                employees.add(mapEmployee(results));
            }
        }
        return employees;
    }

    public Optional<Employee> findById(int employeeId) throws SQLException {
        String sql = """
                SELECT employee_id, name, department, salary
                FROM employees WHERE employee_id = ?
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? Optional.of(mapEmployee(results)) : Optional.empty();
            }
        }
    }

    public boolean updateSalary(int employeeId, java.math.BigDecimal salary) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE employees SET salary = ? WHERE employee_id = ?")) {
            statement.setBigDecimal(1, salary);
            statement.setInt(2, employeeId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int employeeId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM employees WHERE employee_id = ?")) {
            statement.setInt(1, employeeId);
            return statement.executeUpdate() == 1;
        }
    }

    private Employee mapEmployee(ResultSet results) throws SQLException {
        return new Employee(results.getInt("employee_id"), results.getString("name"),
                results.getString("department"), results.getBigDecimal("salary"));
    }
}
