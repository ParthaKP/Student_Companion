package studentcompanion.gui;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import studentcompanion.StudentService;
import studentcompanion.database.StudentRepository;
import studentcompanion.model.RegularStudent;
import studentcompanion.model.ScholarshipStudent;
import studentcompanion.model.Student;

public class AdminGUI {
    public static void main(String[] args) {
        createWindow();
    }

    private static void createWindow() {
        JFrame frame = new JFrame("Student Companion Admin");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(640, 180);
        frame.setLayout(new FlowLayout());

        JLabel status = new JLabel("Choose an administration action");
        JButton add = new JButton("Add Student");
        JButton view = new JButton("View Students");
        JButton performance = new JButton("Display Performance");
        JButton exit = new JButton("Exit");

        StudentRepository repository = new StudentRepository("database/student_companion.db");
        try {
            repository.initialize();
        } catch (Exception e) {
            status.setText("Database setup failed: " + e.getMessage());
        }

        // Anonymous ActionListener follows the lab manual's event handling example.
        add.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                try {
                    String name = JOptionPane.showInputDialog(frame, "Student name:");
                    if (name == null) return;
                    String usn = JOptionPane.showInputDialog(frame, "USN:");
                    if (usn == null) return;
                    String department = JOptionPane.showInputDialog(frame, "Department:");
                    if (department == null) return;
                    int semester = Integer.parseInt(JOptionPane.showInputDialog(frame, "Semester (1-8):"));
                    String email = JOptionPane.showInputDialog(frame, "Email:");
                    int age = Integer.parseInt(JOptionPane.showInputDialog(frame, "Age:"));
                    int marks = Integer.parseInt(JOptionPane.showInputDialog(frame, "Marks (0-100):"));
                    int attendance = Integer.parseInt(JOptionPane.showInputDialog(frame, "Attendance (0-100):"));
                    String[] types = {"Regular", "Scholarship"};
                    int type = JOptionPane.showOptionDialog(frame, "Student type:", "Student Type",
                            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, types, types[0]);
                    if (type < 0) return;

                    Student student;
                    if (type == 1) {
                        student = new ScholarshipStudent(0, name, usn, department, semester, email, age, marks, attendance);
                    } else {
                        student = new RegularStudent(0, name, usn, department, semester, email, age, marks, attendance);
                    }
                    new StudentService(repository).register(student);
                    status.setText("Registered " + name + ".");
                } catch (Exception e) {
                    status.setText("Could not add student: " + e.getMessage());
                }
            }
        });

        view.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                try {
                    List<Student> students = repository.findAll();
                    StringBuilder text = new StringBuilder();
                    for (Student student : students) text.append(student.displayProfile()).append('\n');
                    if (students.isEmpty()) text.append("No students registered.");
                    JOptionPane.showMessageDialog(frame, text.toString(), "Student Profiles", JOptionPane.INFORMATION_MESSAGE);
                    status.setText("Displayed " + students.size() + " student profiles.");
                } catch (Exception e) {
                    status.setText("Database error: " + e.getMessage());
                }
            }
        });

        performance.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                try {
                    List<Student> students = repository.findAll();
                    if (students.isEmpty()) {
                        status.setText("No student marks available yet.");
                        return;
                    }
                    double average = students.stream().mapToInt(Student::getMarks).average().orElse(0.0);
                    Student topper = students.stream().max(java.util.Comparator.comparingInt(Student::getMarks)).orElse(null);
                    status.setText(String.format("Average %.1f · topper %s (%d)", average, topper.getName(), topper.getMarks()));
                } catch (Exception e) {
                    status.setText("Database error: " + e.getMessage());
                }
            }
        });

        exit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                frame.dispose();
            }
        });

        frame.add(add);
        frame.add(view);
        frame.add(performance);
        frame.add(exit);
        frame.add(status);
        frame.setVisible(true);
    }
}
