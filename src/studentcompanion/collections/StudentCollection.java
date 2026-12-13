package studentcompanion.collections;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import studentcompanion.model.Student;
public class StudentCollection {
    private final List<Student> students = new ArrayList<>();

    public void add(Student student) {
        students.add(student);
    }

    public List<Student> all() {
        return new ArrayList<>(students);
    }

    public Student findByUsn(String usn) {
        for (Student student : students) {
            if (student.getUsn().equalsIgnoreCase(usn)) {
                return student;
            }
        }
        return null;
    }

    public List<Student> sortedByName() {
        List<Student> result = all();
        Collections.sort(result, (first, second) ->
                first.getName().compareToIgnoreCase(second.getName()));
        return result;
    }
}
