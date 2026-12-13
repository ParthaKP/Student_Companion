package studentcompanion.model;

public class ScholarshipStudent extends Student {
    public ScholarshipStudent(int id, String name, String usn, String department,
            int semester, String email, int age, int marks, int attendance) {
        super(id, name, usn, department, semester, email, age, marks, attendance);
    }

    @Override
    public String displayProfile() {
        return "Scholarship: " + super.displayProfile();
    }

    @Override
    public double scholarshipDiscount() {
        return 0.25;
    }

    @Override
    public String getStudentType() {
        return "Scholarship";
    }
}
