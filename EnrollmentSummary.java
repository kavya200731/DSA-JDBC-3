import java.math.BigDecimal;

public class EnrollmentSummary {
    private final int enrollmentId;
    private final String studentName;
    private final String courseName;
    private final BigDecimal amountPaid;
    private final BigDecimal pendingAmount;
    private final String status;

    public EnrollmentSummary(int enrollmentId, String studentName, String courseName,
                             BigDecimal amountPaid, BigDecimal pendingAmount, String status) {
        this.enrollmentId = enrollmentId;
        this.studentName = studentName;
        this.courseName = courseName;
        this.amountPaid = amountPaid;
        this.pendingAmount = pendingAmount;
        this.status = status;
    }

    @Override
    public String toString() {
        return enrollmentId + " | " + studentName + " | " + courseName
                + " | paid: ₹" + amountPaid + " | pending: ₹" + pendingAmount
                + " | " + status;
    }
}
