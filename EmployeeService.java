import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EmployeeService {
    private final EmployeeDAO employeeDAO;

    public EmployeeService(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    public void addEmployee(Employee employee) throws SQLException {
        if (employee.getEmployeeId() <= 0 || employee.getName().isBlank()
                || employee.getDepartment().isBlank() || employee.getSalary().signum() < 0) {
            throw new IllegalArgumentException("Enter a valid ID, name, department, and salary.");
        }
        employeeDAO.insert(employee);
    }

    public List<Employee> getAllEmployees() throws SQLException {
        return employeeDAO.findAll();
    }

    public Optional<Employee> findEmployee(int employeeId) throws SQLException {
        return employeeDAO.findById(employeeId);
    }

    public boolean updateSalary(int employeeId, BigDecimal salary) throws SQLException {
        if (employeeId <= 0 || salary.signum() < 0) {
            throw new IllegalArgumentException("Employee ID must be positive and salary non-negative.");
        }
        return employeeDAO.updateSalary(employeeId, salary);
    }

    public boolean deleteEmployee(int employeeId) throws SQLException {
        if (employeeId <= 0) {
            throw new IllegalArgumentException("Employee ID must be positive.");
        }
        return employeeDAO.delete(employeeId);
    }
}
