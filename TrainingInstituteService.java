import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;

public class TrainingInstituteService {
    private final StudentDAO studentDAO;
    private final CourseDAO courseDAO;
    private final EnrollmentDAO enrollmentDAO;
    private ArrayList<Student> students = new ArrayList<>();
    private HashMap<Integer, Course> courses = new HashMap<>();

    public TrainingInstituteService(StudentDAO studentDAO, CourseDAO courseDAO,
                                    EnrollmentDAO enrollmentDAO) {
        this.studentDAO = studentDAO;
        this.courseDAO = courseDAO;
        this.enrollmentDAO = enrollmentDAO;
    }

    public void refresh() throws SQLException {
        ArrayList<Student> loadedStudents = studentDAO.findAll();
        HashMap<Integer, Course> loadedCourses = courseDAO.findAll();
        students = loadedStudents;
        courses = loadedCourses;
    }

    public ArrayList<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public HashMap<Integer, Course> getCourses() {
        return new HashMap<>(courses);
    }

    public Optional<Student> findStudentById(int studentId) throws SQLException {
        return studentDAO.findById(studentId);
    }

    public Student addStudent(String name, String email, String phone, String department)
            throws SQLException {
        requireText(name, "Student name");
        requireText(email, "Email");
        requireText(phone, "Phone");
        requireText(department, "Department");
        Student student = studentDAO.insert(name, email, phone, department);
        students.add(student);
        return student;
    }

    public Course addCourse(String name, BigDecimal fee, int duration) throws SQLException {
        requireText(name, "Course name");
        if (fee == null || fee.signum() < 0 || duration <= 0) {
            throw new IllegalArgumentException("Course fee must be non-negative and duration positive.");
        }
        Course course = courseDAO.insert(name, fee, duration);
        courses.put(course.getCourseId(), course);
        return course;
    }

    public boolean updateStudent(Student student) throws SQLException {
        validateStudent(student);
        if (!studentDAO.update(student)) {
            return false;
        }
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getStudentId() == student.getStudentId()) {
                students.set(i, student);
                break;
            }
        }
        return true;
    }

    public boolean deleteStudent(int studentId) throws SQLException {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be positive.");
        }
        if (!studentDAO.delete(studentId)) {
            return false;
        }
        students.removeIf(student -> student.getStudentId() == studentId);
        return true;
    }

    public int enroll(int studentId, int courseId, BigDecimal amountPaid) throws SQLException {
        if (studentId <= 0 || courseId <= 0 || amountPaid == null) {
            throw new IllegalArgumentException("Enter valid student, course, and payment details.");
        }
        return enrollmentDAO.enroll(studentId, courseId, amountPaid);
    }

    public ArrayList<EnrollmentSummary> getEnrollmentSummaries() throws SQLException {
        return enrollmentDAO.findFeeSummaries();
    }

    public ArrayList<StudentCourseSummary> getStudentCourses() throws SQLException {
        return enrollmentDAO.findStudentCourses();
    }

    public ArrayList<CourseCollectionSummary> getCourseCollections() throws SQLException {
        return enrollmentDAO.findCourseCollections();
    }

    private void validateStudent(Student student) {
        if (student == null || student.getStudentId() <= 0) {
            throw new IllegalArgumentException("Student ID must be positive.");
        }
        requireText(student.getStudentName(), "Student name");
        requireText(student.getEmail(), "Email");
        requireText(student.getPhone(), "Phone");
        requireText(student.getDepartment(), "Department");
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
    }
}
