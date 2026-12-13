package studentcompanion.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import studentcompanion.model.RegularStudent;
import studentcompanion.model.ScholarshipStudent;
import studentcompanion.model.Student;

public class StudentRepository {
    private final String url;

    public StudentRepository(String databaseFile) {
        url = "jdbc:sqlite:" + databaseFile;
    }

    public void initialize() throws SQLException {
        String createTable = "CREATE TABLE IF NOT EXISTS students ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "usn TEXT NOT NULL COLLATE NOCASE UNIQUE, "
                + "department TEXT, semester INTEGER, email TEXT, age INTEGER, "
                + "marks INTEGER, attendance INTEGER DEFAULT 0, "
                + "student_type TEXT NOT NULL DEFAULT 'Regular')";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(createTable);

            // Add this field when an older project database is opened.
            boolean hasStudentType = false;
            try (ResultSet columns = statement.executeQuery("PRAGMA table_info(students)")) {
                while (columns.next()) {
                    if (columns.getString("name").equals("student_type")) {
                        hasStudentType = true;
                    }
                }
            }
            if (!hasStudentType) {
                statement.executeUpdate("ALTER TABLE students ADD COLUMN "
                        + "student_type TEXT NOT NULL DEFAULT 'Regular'");
            }
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS assignments ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, "
                    + "description TEXT NOT NULL DEFAULT '', due_date TEXT NOT NULL DEFAULT '', "
                    + "completed INTEGER NOT NULL DEFAULT 0, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)");
        }
    }

    public void insert(Student student) throws SQLException {
        String sql = "INSERT INTO students(name,usn,department,semester,email,age,marks,attendance,student_type) "
                + "VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStudentFields(statement, student);
            statement.setString(9, student.getStudentType());
            statement.executeUpdate();
        }
    }

    public List<Student> findAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery("SELECT * FROM students ORDER BY name")) {
            while (results.next()) {
                students.add(readStudent(results));
            }
        }
        return students;
    }

    public Student findByUsn(String usn) throws SQLException {
        String sql = "SELECT * FROM students WHERE usn=? COLLATE NOCASE";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, usn);
            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return readStudent(results);
                }
                return null;
            }
        }
    }

    public Student findById(int id) throws SQLException {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM students WHERE id=?")) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? readStudent(results) : null;
            }
        }
    }

    public boolean deleteById(int id) throws SQLException {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement("DELETE FROM students WHERE id=?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public List<java.util.Map<String, Object>> findAssignments() throws SQLException {
        List<java.util.Map<String, Object>> items = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT * FROM assignments ORDER BY due_date, id")) {
            while (rows.next()) {
                java.util.Map<String, Object> item = new java.util.LinkedHashMap<>();
                item.put("id", rows.getInt("id"));
                item.put("title", rows.getString("title"));
                item.put("description", rows.getString("description"));
                item.put("dueDate", rows.getString("due_date"));
                item.put("completed", rows.getInt("completed") != 0);
                items.add(item);
            }
        }
        return items;
    }

    public int saveAssignment(Integer id, String title, String description, String dueDate, boolean completed)
            throws SQLException {
        try (Connection connection = DriverManager.getConnection(url)) {
            if (id == null) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO assignments(title,description,due_date,completed) VALUES(?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, title); statement.setString(2, description);
                    statement.setString(3, dueDate); statement.setInt(4, completed ? 1 : 0);
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) { return keys.next() ? keys.getInt(1) : 0; }
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE assignments SET title=?,description=?,due_date=?,completed=? WHERE id=?")) {
                statement.setString(1, title); statement.setString(2, description);
                statement.setString(3, dueDate); statement.setInt(4, completed ? 1 : 0); statement.setInt(5, id);
                statement.executeUpdate();
                return id;
            }
        }
    }

    public boolean deleteAssignment(int id) throws SQLException {
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement("DELETE FROM assignments WHERE id=?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public void update(String originalUsn, Student student) throws SQLException {
        String sql = "UPDATE students SET name=?,usn=?,department=?,semester=?,email=?,age=?,"
                + "marks=?,attendance=?,student_type=? WHERE usn=? COLLATE NOCASE";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStudentFields(statement, student);
            statement.setString(9, student.getStudentType());
            statement.setString(10, originalUsn);
            statement.executeUpdate();
        }
    }

    public void delete(String usn) throws SQLException {
        String sql = "DELETE FROM students WHERE usn=? COLLATE NOCASE";
        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, usn);
            statement.executeUpdate();
        }
    }

    private void fillStudentFields(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.getName());
        statement.setString(2, student.getUsn());
        statement.setString(3, student.getDepartment());
        statement.setInt(4, student.getSemester());
        statement.setString(5, student.getEmail());
        statement.setInt(6, student.getAge());
        statement.setInt(7, student.getMarks());
        statement.setInt(8, student.getAttendance());
    }

    private Student readStudent(ResultSet row) throws SQLException {
        int id = row.getInt("id");
        String name = row.getString("name");
        String usn = row.getString("usn");
        String department = row.getString("department");
        int semester = row.getInt("semester");
        String email = row.getString("email");
        int age = row.getInt("age");
        int marks = row.getInt("marks");
        int attendance = row.getInt("attendance");

        // Restore the child class so overridden methods still use runtime polymorphism.
        if ("Scholarship".equalsIgnoreCase(row.getString("student_type"))) {
            return new ScholarshipStudent(id, name, usn, department, semester,
                    email, age, marks, attendance);
        }
        return new RegularStudent(id, name, usn, department, semester,
                email, age, marks, attendance);
    }
}
