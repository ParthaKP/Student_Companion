package studentcompanion.reports;
import studentcompanion.model.Student;

public class StudentDetailsReport implements StudentReport {
    @Override
    public String generate(Student student) {
        return "Student details: " + student.displayProfile(true);
    }
}
