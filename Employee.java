import java.math.BigDecimal;

public class Employee {
    private final int employeeId;
    private final String name;
    private final String department;
    private BigDecimal salary;

    public Employee(int employeeId, String name, String department, BigDecimal salary) {
        this.employeeId = employeeId;
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    @Override
    public String toString() {
        return employeeId + " | " + name + " | " + department + " | ₹" + salary;
    }
}
