package studentcompanion.reports;
import studentcompanion.model.Student;

public class MarksReport implements StudentReport {
    @Override
    public String generate(Student student) {
        return "Marks report: " + student.getName() + " scored " + student.getMarks() + "/100.";
    }
}
