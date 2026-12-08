import java.math.BigDecimal;

public class Student {
    private final int studentId;
    private final String name;
    private final String department;
    private final BigDecimal marks;

    public Student(int studentId, String name, String department, BigDecimal marks) {
        this.studentId = studentId;
        this.name = name;
        this.department = department;
        this.marks = marks;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public BigDecimal getMarks() {
        return marks;
    }

    @Override
    public String toString() {
        return studentId + " | " + name + " | " + department + " | marks: " + marks;
    }
}
