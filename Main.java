import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        TrainingInstituteService service = new TrainingInstituteService(
                new StudentDAO(), new CourseDAO(), new EnrollmentDAO());
        try {
            service.refresh();
            runMenu(service);
        } catch (SQLException e) {
            reportDatabaseError(e);
        }
    }

    private static void runMenu(TrainingInstituteService service) throws SQLException {
        while (true) {
            System.out.println("""
                    \nTraining Institute Management
                    1. Add student
                    2. Add course
                    3. Enroll student in course
                    4. Display all students
                    5. Display all courses
                    6. Search student by ID
                    7. Update student details
                    8. Delete student
                    9. Display students and their courses
                    10. Display pending fees per enrollment
                    11. Display total collected per course
                    0. Exit
                    """);
            try {
                switch (readInt("Choose: ")) {
                    case 1 -> addStudent(service);
                    case 2 -> addCourse(service);
                    case 3 -> enrollStudent(service);
                    case 4 -> service.getStudents().forEach(System.out::println);
                    case 5 -> service.getCourses().values().forEach(System.out::println);
                    case 6 -> service.findStudentById(readInt("Student ID: "))
                            .ifPresentOrElse(System.out::println,
                                    () -> System.out.println("Student not found."));
                    case 7 -> updateStudent(service);
                    case 8 -> deleteStudent(service);
                    case 9 -> service.getStudentCourses().forEach(System.out::println);
                    case 10 -> service.getEnrollmentSummaries().forEach(System.out::println);
                    case 11 -> service.getCourseCollections().forEach(System.out::println);
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException e) {
                reportDatabaseError(e);
            } catch (IllegalArgumentException e) {
                System.err.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private static void addStudent(TrainingInstituteService service) throws SQLException {
        Student student = service.addStudent(prompt("Student name: "), prompt("Email: "),
                prompt("Phone: "), prompt("Department: "));
        System.out.println("Student inserted: " + student);
    }

    private static void addCourse(TrainingInstituteService service) throws SQLException {
        Course course = service.addCourse(prompt("Course name: "),
                readAmount("Course fee: "), readInt("Duration in months: "));
        System.out.println("Course inserted: " + course);
    }

    private static void enrollStudent(TrainingInstituteService service) throws SQLException {
        int enrollmentId = service.enroll(readInt("Student ID: "), readInt("Course ID: "),
                readAmount("Amount paid: "));
        System.out.println("Enrollment created with ID " + enrollmentId + ".");
    }

    private static void updateStudent(TrainingInstituteService service) throws SQLException {
        int id = readInt("Student ID to update: ");
        Student current = service.findStudentById(id).orElse(null);
        if (current == null) {
            System.out.println("Student not found.");
            return;
        }
        Student updated = new Student(id, prompt("Student name: "), prompt("Email: "),
                prompt("Phone: "), prompt("Department: "));
        System.out.println(service.updateStudent(updated)
                ? "Student updated." : "Student not found.");
    }

    private static void deleteStudent(TrainingInstituteService service) throws SQLException {
        boolean deleted = service.deleteStudent(readInt("Student ID to delete: "));
        System.out.println(deleted ? "Student deleted." : "Student not found.");
    }

    private static void reportDatabaseError(SQLException exception) {
        String state = exception.getSQLState();
        if (state != null && state.startsWith("23")) {
            System.err.println("Database constraint prevented the operation: "
                    + exception.getMessage());
        } else {
            System.err.println("Database operation failed: " + exception.getMessage());
        }
    }

    private static String prompt(String message) {
        System.out.print(message);
        return INPUT.nextLine().trim();
    }

    private static int readInt(String message) {
        String value = prompt(message);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid whole number: " + value, e);
        }
    }

    private static BigDecimal readAmount(String message) {
        String value = prompt(message);
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid amount: " + value, e);
        }
    }
}
