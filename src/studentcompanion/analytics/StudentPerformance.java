package studentcompanion.analytics;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import studentcompanion.model.Student;
public class StudentPerformance {
    public static void analyze(List<Student> students) {
        System.out.println("Total students: " + students.size());
        double average = students.stream()
                .mapToInt(Student::getMarks)
                .average()
                .orElse(0.0);
        System.out.printf("Class average: %.2f%n", average);

        System.out.println("Above average:");
        students.stream()
                .filter(student -> student.getMarks() > average)
                .forEach(System.out::println);

        Optional<Student> topper = students.stream()
                .max(Comparator.comparingInt(Student::getMarks));
        topper.ifPresent(student -> System.out.println(
                "Top performer: " + student.getName() + " (" + student.getMarks() + ")"));
        System.out.println("Highest marks: " + topper.map(Student::getMarks).orElse(0));
    }
}
