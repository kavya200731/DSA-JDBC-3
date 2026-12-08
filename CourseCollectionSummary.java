import java.math.BigDecimal;

public class CourseCollectionSummary {
    private final int courseId;
    private final String courseName;
    private final BigDecimal amountCollected;

    public CourseCollectionSummary(int courseId, String courseName, BigDecimal amountCollected) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.amountCollected = amountCollected;
    }

    @Override
    public String toString() {
        return courseId + " | " + courseName + " | collected: ₹" + amountCollected;
    }
}
