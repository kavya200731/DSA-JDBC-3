public class Student {
    private final int studentId;
    private final String studentName;
    private final String email;
    private final String phone;
    private final String department;

    public Student(int studentId, String studentName, String email, String phone, String department) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.phone = phone;
        this.department = department;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String toString() {
        return studentId + " | " + studentName + " | " + email + " | " + phone + " | "
                + department;
    }
}
