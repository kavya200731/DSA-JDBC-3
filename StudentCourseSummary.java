public class StudentCourseSummary {
    private final String studentName;
    private final String courseName;

    public StudentCourseSummary(String studentName, String courseName) {
        this.studentName = studentName;
        this.courseName = courseName;
    }

    @Override
    public String toString() {
        return studentName + " | " + courseName;
    }
}
