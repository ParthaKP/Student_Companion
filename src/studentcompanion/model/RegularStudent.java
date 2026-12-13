package studentcompanion.model;

public class RegularStudent extends Student {
    public RegularStudent(int id, String name, String usn, String department,
            int semester, String email, int age, int marks, int attendance) {
        super(id, name, usn, department, semester, email, age, marks, attendance);
    }

    @Override
    public String displayProfile() {
        return "Regular: " + super.displayProfile();
    }
}
