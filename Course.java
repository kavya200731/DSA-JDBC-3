import java.math.BigDecimal;

public class Course {
    private final int courseId;
    private final String courseName;
    private final BigDecimal courseFee;
    private final int duration;

    public Course(int courseId, String courseName, BigDecimal courseFee, int duration) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseFee = courseFee;
        this.duration = duration;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public BigDecimal getCourseFee() {
        return courseFee;
    }

    public int getDuration() {
        return duration;
    }

    @Override
    public String toString() {
        return courseId + " | " + courseName + " | fee: ₹" + courseFee + " | "
                + duration + " months";
    }
}
