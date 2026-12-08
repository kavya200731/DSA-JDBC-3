import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentService {
    private final StudentDAO studentDAO;
    private ArrayList<Student> students = new ArrayList<>();

    public StudentService(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    public void refresh() throws SQLException {
        students = studentDAO.findAll();
    }

    public ArrayList<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public List<Student> findByDepartment(String department) {
        return students.stream()
                .filter(student -> student.getDepartment().equalsIgnoreCase(department))
                .toList();
    }

    public Optional<Student> highestMarks() {
        return students.stream().max((first, second) -> first.getMarks().compareTo(second.getMarks()));
    }

    public void addStudent(Student student) throws SQLException {
        if (student.getStudentId() <= 0 || student.getName().isBlank()
                || student.getDepartment().isBlank() || student.getMarks().signum() < 0) {
            throw new IllegalArgumentException("Enter valid student details.");
        }
        studentDAO.insert(student);
        refresh();
    }
}
