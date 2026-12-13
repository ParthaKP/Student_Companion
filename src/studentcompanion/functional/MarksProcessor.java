package studentcompanion.functional;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import studentcompanion.model.Student;
public class MarksProcessor {
    public static void process(List<Student> students) {
        Predicate<Student> above60 = student -> student.getMarks() > 60;
        Function<Student, Integer> doubled = student -> student.getMarks() * 2;
        Consumer<Student> showStudent = student ->
                System.out.println(student.getName() + " marks=" + student.getMarks());

        System.out.println("Students scoring above 60:");
        students.stream()
                .filter(above60)
                .forEach(showStudent);

        System.out.println("Doubled marks for all students:");
        students.stream()
                .map(doubled)
                .forEach(System.out::println);
    }
}
