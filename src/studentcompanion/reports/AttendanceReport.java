package studentcompanion.reports;
import studentcompanion.model.Student;

public class AttendanceReport implements StudentReport {
    @Override
    public String generate(Student student) {
        return "Attendance report: " + student.getName() + " has "
                + student.getAttendance() + "% attendance.";
    }
}
