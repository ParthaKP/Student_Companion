package studentcompanion.model;

public class Student {
    private static int studentCount = 0;
    private int id;
    private String name, usn, department, email;
    private int semester, age, marks, attendance;

    // The short constructor chains to the full constructor with sensible defaults.
    public Student(String name, String usn) {
        this(name, usn, "", 1, "", 18, 0);
    }

    public Student(String name, String usn, String department, int semester, String email, int age, int marks) {
        this(0, name, usn, department, semester, email, age, marks, 0);
    }

    public Student(int id, String name, String usn, String department, int semester, String email, int age, int marks, int attendance) {
        this.id = id;
        this.name = name;
        this.usn = usn;
        this.department = department;
        this.semester = semester;
        this.email = email;
        this.age = age;
        this.marks = marks;
        this.attendance = attendance;
        studentCount++;
    }

    public int getId() { return id; }
    public void setId(int value) { id = value; }
    public String getName() { return name; }
    public void setName(String value) { name = value; }
    public String getUsn() { return usn; }
    public void setUsn(String value) { usn = value; }
    public String getDepartment() { return department; }
    public void setDepartment(String value) { department = value; }
    public int getSemester() { return semester; }
    public void setSemester(int value) { semester = value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { email = value; }
    public int getAge() { return age; }
    public void setAge(int value) { age = value; }
    public int getMarks() { return marks; }
    public void setMarks(int value) { marks = value; }
    public int getAttendance() { return attendance; }
    public void setAttendance(int value) { attendance = value; }
    public static int getStudentCount() { return studentCount; }

    public String displayProfile() {
        return usn + " | " + name + " | " + department + " | sem " + semester
                + " | age " + age + " | marks " + marks + " | attendance " + attendance + "%";
    }

    // Overloaded display method: callers can choose whether contact details appear.
    public String displayProfile(boolean includeContact) {
        return displayProfile() + (includeContact ? " | " + email : "");
    }

    public double scholarshipDiscount() { return 0.0; }
    public String getStudentType() { return "Regular"; }

    @Override
    public String toString() { return displayProfile(); }
}
