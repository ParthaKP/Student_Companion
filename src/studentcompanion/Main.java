package studentcompanion;

import java.sql.SQLException;
import java.util.Scanner;
import studentcompanion.analytics.StudentPerformance;
import studentcompanion.collections.StudentCollection;
import studentcompanion.database.StudentRepository;
import studentcompanion.exceptions.AbnormalConditionsDemo;
import studentcompanion.functional.MarksProcessor;
import studentcompanion.model.RegularStudent;
import studentcompanion.model.ScholarshipStudent;
import studentcompanion.model.Student;
import studentcompanion.reports.AttendanceReport;
import studentcompanion.reports.MarksReport;
import studentcompanion.reports.StudentDetailsReport;
import studentcompanion.reports.StudentReport;
import studentcompanion.threading.MathChallenge;

public class Main {
    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        StudentRepository repository = new StudentRepository("database/student_companion.db");
        try {
            repository.initialize();
        } catch (SQLException e) {
            System.out.println("Database setup failed: " + e.getMessage());
            return;
        }

        while (true) {
            showMenu();
            int choice = readInt("Choice: ");
            try {
                if (choice == 1) register(repository);
                else if (choice == 2) repository.findAll().forEach(System.out::println);
                else if (choice == 3) updateMarks(repository);
                else if (choice == 4) delete(repository);
                else if (choice == 5) StudentPerformance.analyze(repository.findAll());
                else if (choice == 6) collectionTools(repository);
                else if (choice == 7) showReport(repository);
                else if (choice == 8) MathChallenge.start();
                else if (choice == 9) updateProfile(repository);
                else if (choice == 10) AbnormalConditionsDemo.run();
                else if (choice == 0) return;
                else System.out.println("Choose a listed option.");
            } catch (Exception e) {
                System.out.println("Could not complete action: " + e.getMessage());
            }
        }
    }

    private static void showMenu() {
        System.out.println("\nSTUDENT COMPANION");
        System.out.println("1 Register  2 View  3 Update marks  4 Delete  5 Analytics");
        System.out.println("6 Collection tools  7 Reports  8 Math Challenge  9 Update profile  10 Lab 4 demo  0 Exit");
    }

    private static void register(StudentRepository repository) throws Exception {
        String name = read("Name: ");
        String usn = read("USN: ");
        String department = read("Department: ");
        int semester = readInt("Semester (1-8): ");
        String email = read("Email: ");
        int age = readInt("Age: ");
        int marks = readInt("Marks (0-100): ");
        int attendance = readInt("Attendance (0-100): ");
        int type = readInt("Student type (1 Regular, 2 Scholarship): ");
        if (type != 1 && type != 2) {
            throw new IllegalArgumentException("Choose 1 for Regular or 2 for Scholarship.");
        }

        Student student;
        if (type == 2) {
            student = new ScholarshipStudent(0, name, usn, department, semester, email, age, marks, attendance);
        } else {
            student = new RegularStudent(0, name, usn, department, semester, email, age, marks, attendance);
        }
        new StudentService(repository).register(student);
        System.out.println("Student registered.");
    }

    private static void updateMarks(StudentRepository repository) throws Exception {
        String usn = read("USN: ");
        Student student = repository.findByUsn(usn);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        student.setMarks(readInt("New marks (0-100): "));
        new StudentService(repository).update(usn, student);
        System.out.println("Marks updated.");
    }

    private static void updateProfile(StudentRepository repository) throws Exception {
        String originalUsn = read("USN to update: ");
        Student student = repository.findByUsn(originalUsn);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        student.setName(read("Name: "));
        student.setUsn(read("New USN: "));
        student.setDepartment(read("Department: "));
        student.setSemester(readInt("Semester (1-8): "));
        student.setEmail(read("Email: "));
        student.setAge(readInt("Age: "));
        student.setMarks(readInt("Marks (0-100): "));
        student.setAttendance(readInt("Attendance (0-100): "));
        new StudentService(repository).update(originalUsn, student);
        System.out.println("Student profile updated.");
    }

    private static void delete(StudentRepository repository) throws SQLException {
        String usn = read("USN to delete: ");
        Student student = repository.findByUsn(usn);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        repository.delete(usn);
        System.out.println("Student deleted.");
    }

    private static void collectionTools(StudentRepository repository) throws SQLException {
        StudentCollection collection = new StudentCollection();
        for (Student student : repository.findAll()) collection.add(student);
        System.out.println("Students sorted by name:");
        collection.sortedByName().forEach(System.out::println);
        String usn = read("Search USN (press Enter to skip): ");
        if (!usn.isEmpty()) {
            Student found = collection.findByUsn(usn);
            System.out.println(found == null ? "Student not found." : found);
        }
        System.out.println("Functional marks processing:");
        MarksProcessor.process(collection.all());
    }

    private static void showReport(StudentRepository repository) throws SQLException {
        Student student = repository.findByUsn(read("Student USN: "));
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }
        System.out.println("1 Marks  2 Details  3 Attendance");
        int choice = readInt("Report: ");
        StudentReport report;
        if (choice == 1) report = new MarksReport();
        else if (choice == 2) report = new StudentDetailsReport();
        else if (choice == 3) report = new AttendanceReport();
        else {
            System.out.println("Choose a listed report.");
            return;
        }
        System.out.println(report.generate(student));
    }

    private static String read(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(read(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number.");
            }
        }
    }
}
