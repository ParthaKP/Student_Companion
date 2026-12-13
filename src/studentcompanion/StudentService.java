package studentcompanion;

import java.sql.SQLException;
import studentcompanion.database.StudentRepository;
import studentcompanion.exceptions.DuplicateStudentException;
import studentcompanion.exceptions.InvalidAgeException;
import studentcompanion.exceptions.InvalidMarksException;
import studentcompanion.model.Student;
public class StudentService {
    private final StudentRepository repository;
    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public void register(Student student) throws SQLException, DuplicateStudentException,
            InvalidAgeException, InvalidMarksException {
        validate(student, null);
        repository.insert(student);
    }

    public void update(String originalUsn, Student student) throws SQLException,
            DuplicateStudentException, InvalidAgeException, InvalidMarksException {
        validate(student, originalUsn);
        repository.update(originalUsn, student);
    }

    // Keep registration and profile edits under the same validation rules.
    private void validate(Student student, String originalUsn) throws SQLException,
            DuplicateStudentException, InvalidAgeException, InvalidMarksException {
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        if (!isValidUsn(student.getUsn())) {
            throw new IllegalArgumentException("USN must contain 4 to 15 letters or digits.");
        }
        if (student.getSemester() < 1 || student.getSemester() > 8) {
            throw new IllegalArgumentException("Semester must be between 1 and 8.");
        }
        if (student.getAge() < 15 || student.getAge() > 100) {
            throw new InvalidAgeException("Age must be between 15 and 100.");
        }
        if (student.getMarks() < 0 || student.getMarks() > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100.");
        }
        if (student.getAttendance() < 0 || student.getAttendance() > 100) {
            throw new IllegalArgumentException("Attendance must be between 0 and 100.");
        }
        Student existing = repository.findByUsn(student.getUsn());
        if (existing != null && !student.getUsn().equalsIgnoreCase(originalUsn)) {
            throw new DuplicateStudentException("A student with this USN is already registered.");
        }
    }

    private boolean isValidUsn(String usn) {
        if (usn == null || usn.length() < 4 || usn.length() > 15) {
            return false;
        }
        for (int index = 0; index < usn.length(); index++) {
            char character = usn.charAt(index);
            boolean uppercaseLetter = character >= 'A' && character <= 'Z';
            boolean lowercaseLetter = character >= 'a' && character <= 'z';
            boolean digit = character >= '0' && character <= '9';
            if (!uppercaseLetter && !lowercaseLetter && !digit) {
                return false;
            }
        }
        return true;
    }
}
