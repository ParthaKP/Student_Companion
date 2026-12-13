# Student Companion — Lab 13 Practical Revision Guide

This guide follows the **1BAIL306 OOPs with Java Programming Lab Manual [Record Book], Scheme 2025**. The manual defines Lab 13 as revision of Labs 1–12, attendance at the instructor-announced mobile app demo, and submission of a MOOC certificate. It says Lab 13 has **no new program**. The sections below help you demonstrate the project programs from Labs 1–12.

The project adapts several record-book examples to the Student Companion theme. For instance, `Student` takes the place of the manual's `Cube`, student subclasses take the place of `Animal` and `Dog`, and reports take the place of the manual's shapes. Explain the same prescribed concept using the project code. When you need the manual's exact sample output, refer to that lab's output page in the record book.

## Before you demonstrate

From the project directory, first show the tool versions and build the project:

```sh
java -version
javac -version
mvn -version
mvn clean package
mvn org.apache.maven.plugins:maven-dependency-plugin:3.11.0:copy-dependencies
```

Lab 1 also asks for a Git repository. If this project copy has not been initialized for your practical, demonstrate `git init`, `git add .`, `git commit -m "Initial Student Companion project"`, and `git log --oneline` as in the manual. Use your configured Git identity.

The lab menu is `studentcompanion.Main`. Run it with:

```sh
java -cp 'target/classes:target/dependency/*' studentcompanion.Main
```

Use new, unique demo USNs such as `LAB13A001` and `LAB13B001`. The database is persistent, so avoid reusing a USN already in the database. For GUI, network, and Servlet demonstrations, stop the menu or server first if it is using the same port or database. After demonstrating, remove only your demo records if the instructor permits it.

## Lab 1 — Toolchain, classes, objects, constructors *(manual pp. 5–9)*

**Manual aim:** JDK, Maven, command line/IDE, Git, classes, objects, constructors, and constructor chaining with `this()`.

**Project locations:** [Student.java](/home/chainsaw/Java_project/src/studentcompanion/model/Student.java) — fields and constructors at lines 3–29, static/instance fields at lines 4–7, getters and `getStudentCount()` at lines 31–49. Build settings are in [pom.xml](/home/chainsaw/Java_project/pom.xml); the runnable menu is [Main.java](/home/chainsaw/Java_project/src/studentcompanion/Main.java), `main()`.

**Explain simply:** A class describes what a student record contains. `new Student(...)` creates an object. A constructor sets up that object. `this(...)` calls another constructor in the same class; in Java it must be the first constructor statement. `studentCount` belongs to the class, while `name` and `marks` belong to each object.

**Demonstrate:** Show `Student.java` constructors. Trace the short constructor into the seven-argument constructor, then into the full constructor. Build with Maven, then select **Register** in the menu to create a student object. Show that the stored profile has its own fields. The manual's `Cube` program prints constructor-order messages; this project does not print those messages, so point out the constructor calls in source rather than claiming those messages appear.

**Expected:** Maven reports `BUILD SUCCESS`; menu registration reports `Student registered.`; viewing shows the student's USN, name, semester, marks, and attendance. The constructor chain is visible in source: 2-argument → 7-argument → 9-argument constructor.

**Viva**

- **Q: What is the difference between a class and an object?** A: A class is the definition; an object is one instance created from it.
- **Q: Why must `this(...)` be first in a constructor?** A: Constructor chaining must run before the rest of that constructor initializes the object.
- **Q: Which `Student` member is static?** A: `studentCount`; it is shared by the class rather than stored separately per student.

## Lab 2 — Method overloading and overriding *(manual pp. 10–12)*

**Manual aim:** Demonstrate overloading and overriding with inheritance.

**Project locations:** [Student.java](/home/chainsaw/Java_project/src/studentcompanion/model/Student.java), `displayProfile()` and `displayProfile(boolean)` at lines 51–59; [RegularStudent.java](/home/chainsaw/Java_project/src/studentcompanion/model/RegularStudent.java), `displayProfile()`; [ScholarshipStudent.java](/home/chainsaw/Java_project/src/studentcompanion/model/ScholarshipStudent.java), `displayProfile()`, `scholarshipDiscount()`, `getStudentType()`; creation of each child class in [Main.java](/home/chainsaw/Java_project/src/studentcompanion/Main.java), `register()`.

**Explain simply:** Overloading uses the same method name with different parameters. Here `displayProfile()` and `displayProfile(true)` are overloads. Overriding is when a child class supplies the same method signature as its parent. `RegularStudent` and `ScholarshipStudent` override `displayProfile()` to add the student type.

**Demonstrate:** Register one regular student and one scholarship student. Choose View. Then run a Details report to see `displayProfile(true)` include contact details. In source, compare the parent method with both child overrides.

**Expected:** A regular profile begins `Regular:` and a scholarship profile begins `Scholarship:`. The details report includes the email after the profile information.

**Viva**

- **Q: How do overloading and overriding differ?** A: Overloading changes the parameter list; overriding keeps the signature and changes the inherited implementation.
- **Q: When is an overloaded method selected?** A: At compile time, from the argument list.
- **Q: Why use `@Override`?** A: It lets the compiler check that the method really overrides a parent method.

## Lab 3 — Packages, interfaces, dynamic polymorphism *(manual pp. 13–16)*

**Manual aim:** Define a package and interface, implement it, and demonstrate dynamic method dispatch.

**Project locations:** report package `src/studentcompanion/reports/`; [StudentReport.java](/home/chainsaw/Java_project/src/studentcompanion/reports/StudentReport.java), `generate(Student)`; `MarksReport`, `StudentDetailsReport`, and `AttendanceReport`, each implementing `generate`; selection and call in [Main.java](/home/chainsaw/Java_project/src/studentcompanion/Main.java), `showReport()` around lines 139–155.

**Explain simply:** A package groups related classes. `StudentReport` is an interface: it requires a `generate(Student)` method. Each report class implements that method differently. `Main` stores the selected implementation in a `StudentReport` variable, and Java calls the correct method for the object's actual class.

**Demonstrate:** Register or select an existing student, choose Reports, and run each report option (marks, details, attendance). Point to the shared interface reference and the three implementations.

**Expected:** For a student named Asha with 86 marks and 95% attendance, outputs include `Marks report: Asha scored 86/100.` and `Attendance report: Asha has 95% attendance.` The details report prints the profile.

**Viva**

- **Q: What does an interface specify?** A: Methods that implementing classes must provide.
- **Q: What is dynamic polymorphism here?** A: One `StudentReport` reference calls the implementation belonging to the selected report object at run time.
- **Q: What does a package do?** A: It groups related Java classes and gives them package-qualified names.

## Lab 4 — Built-in and user-defined exceptions *(manual pp. 17–20)*

**Manual aim:** Cause and handle built-in and user-defined exceptional conditions.

**Project locations:** [AbnormalConditionsDemo.java](/home/chainsaw/Java_project/src/studentcompanion/exceptions/AbnormalConditionsDemo.java), `run()`, `checkAge()`, and `generateStackOverflowError()`; custom types [InvalidAgeException.java](/home/chainsaw/Java_project/src/studentcompanion/exceptions/InvalidAgeException.java), `DuplicateStudentException.java`, and `InvalidMarksException.java`; application input handling in [Main.java](/home/chainsaw/Java_project/src/studentcompanion/Main.java), `readInt()`; input rules in [StudentService.java](/home/chainsaw/Java_project/src/studentcompanion/StudentService.java), `validate()`.

**Explain simply:** Put risky code in `try`; a matching `catch` handles the problem. `throw` raises an exception, `throws` declares that a method can pass one to its caller. A user-defined exception is a class made for an application-specific error.

**Demonstrate:** From the Main menu choose **10 Lab 4 demo**. Then try entering letters at a numeric prompt to show `readInt()` catching `NumberFormatException`; register a duplicate USN or invalid age/marks to see application validation.

**Expected output from the current project:**

```text
Caught NumberFormatException: enter numbers in the application menus.
Caught StackOverflowError demonstration.
Caught OutOfMemoryError demonstration.
Caught InvalidAgeException: Age must be 18 or above to vote.
```

**Manual difference to understand:** The manual fills the heap to produce `OutOfMemoryError`. This project deliberately throws an `OutOfMemoryError` with a safe message instead of exhausting the machine's heap. It demonstrates catching the error but is not the manual's allocation loop. The stack-overflow demonstration does recurse until the JVM raises the error.

**Viva**

- **Q: What is the difference between `throw` and `throws`?** A: `throw` raises an exception; `throws` declares possible exceptions in a method header.
- **Q: Why is `InvalidAgeException` user-defined?** A: It is a project class created to report an age rule violation.
- **Q: Is `OutOfMemoryError` an exception?** A: No. It is an `Error`; this demonstration catches it only to illustrate the manual concept.

## Lab 5 — Generics and Collections Framework *(manual pp. 21–23)*

**Manual aim:** Use a generic collection, add values, sort, and visit values with a for-each loop.

**Project locations:** [StudentCollection.java](/home/chainsaw/Java_project/src/studentcompanion/collections/StudentCollection.java), `List<Student>`/`ArrayList<Student>` at line 7, `add()`, `all()`, `findByUsn()`, and `sortedByName()`; loaded records and for-each in [Main.java](/home/chainsaw/Java_project/src/studentcompanion/Main.java), `collectionTools()` around lines 125–137.

**Explain simply:** `List<Student>` means the list is intended to contain `Student` objects. `ArrayList` is a resizable implementation. `Collections.sort()` orders a list; the project sorts a copy by student name, leaving the collection's original order alone. The for-each loop visits each student.

**Demonstrate:** Register two or more students with names in a deliberately unsorted order. Choose **6 Collection tools**. Observe the sorted list, search for a USN, then press Enter to skip searching if desired.

**Expected:** `Students sorted by name:` followed by the names alphabetically. A found USN prints its profile; an unknown USN prints `Student not found.` The project then runs its marks-processing example.

**Viva**

- **Q: What does `<Student>` mean?** A: The collection is parameterized to hold student objects.
- **Q: Why use `ArrayList`?** A: It is a ready-made list that grows as items are added.
- **Q: What is the advantage of `Collections.sort()` on a copy?** A: It gives sorted output without changing the stored collection order.

## Lab 6 — Functional programming *(manual pp. 24–26)*

**Manual aim:** Demonstrate lambda expressions, `Predicate`, `Function`, `Consumer`, and a method reference.

**Project locations:** [MarksProcessor.java](/home/chainsaw/Java_project/src/studentcompanion/functional/MarksProcessor.java), declarations at lines 9–12 and stream operations at lines 14–22; called from `Main.collectionTools()`.

**Explain simply:** A lambda is a short function value. `Predicate<Student>` tests a student; `Function<Student,Integer>` converts a student to a number; `Consumer<Student>` performs an action. `System.out::println` is a method reference used to print each mapped result. `filter` and `map` create results; they do not change the original student marks.

**Demonstrate:** Have two students with marks above 60 (for example 86 and 72) and one below 60 (for example 55). Choose Collection tools. Show which records pass the predicate and compare with doubled marks.

**Expected with those example marks:** The above-60 section lists the students with 86 and 72. The doubled section prints `172`, `144`, and `110`, including the student with 55.

**Viva**

- **Q: What does a `Predicate` return?** A: A boolean result.
- **Q: What is the difference between `filter` and `map`?** A: `filter` keeps or removes items; `map` transforms each item into a result.
- **Q: What does `System.out::println` mean here?** A: Use the `println` method to consume and print each value.

## Lab 7 — Streams API: student performance analysis *(manual pp. 27–29)*

**Manual aim:** Calculate average marks, list students above average, and identify the top performer with Streams.

**Project locations:** [StudentPerformance.java](/home/chainsaw/Java_project/src/studentcompanion/analytics/StudentPerformance.java), `analyze(List<Student>)`, lines 7–24; called by `Main.main()` when option 5 is selected.

**Explain simply:** A stream processes each student in a list. `mapToInt` extracts marks, `average` calculates the mean, `filter` keeps marks higher than that mean, and `max` finds the highest mark. `Optional` represents a result that might not exist, such as a topper for an empty list.

**Demonstrate:** Register Asha with 86 and Ravi with 72. Choose **5 Analytics**. The average is `(86 + 72) / 2 = 79`. Then demonstrate again with an empty class only if using a separate/approved database; the program safely reports zeros/no topper.

**Expected with Asha and Ravi:** `Total students: 2`, `Class average: 79.00`, Asha appears under Above average, and the topper is Asha with 86.

**Viva**

- **Q: Why call `students.stream()` more than once?** A: A stream is consumed by a terminal operation and cannot be reused.
- **Q: What does `orElse(0.0)` protect against?** A: An empty student list, where no average value exists.
- **Q: How does `max` decide the topper?** A: The comparator compares the students' integer marks.

## Lab 8 — Multithreaded application with three threads *(manual pp. 30–33)*

**Manual aim:** Generate a random integer every second; square evens and cube odds using separate threads.

**Project locations:** [MathChallenge.java](/home/chainsaw/Java_project/src/studentcompanion/threading/MathChallenge.java), `start()`; [NumberGenerator.java](/home/chainsaw/Java_project/src/studentcompanion/threading/NumberGenerator.java), `run()`; [SquareCalculator.java](/home/chainsaw/Java_project/src/studentcompanion/threading/SquareCalculator.java), `run()`; [CubeCalculator.java](/home/chainsaw/Java_project/src/studentcompanion/threading/CubeCalculator.java), `run()`; [SharedNumber.java](/home/chainsaw/Java_project/src/studentcompanion/threading/SharedNumber.java), synchronized setter/getters and `wait()`/`notifyAll()`.

**Explain simply:** Each `Runnable` has work for one thread. The generator publishes a number in the shared object. The square worker waits for an even number; the cube worker waits for an odd number. `synchronized` protects shared state. `wait()` pauses a worker, and `notifyAll()` wakes waiting workers when the value or finish state changes.

**Demonstrate:** Choose **8 Math Challenge** in the console menu. Watch the generated numbers and the matching result lines. Allow about ten seconds for all ten values. The browser's Math Challenge button also starts these same Java threads; the results print in the server terminal.

**Expected:** Ten lines beginning `Generated 1:` through `Generated 10:` appear, interleaved with `Square of n = n²` for even n or `Cube of n = n³` for odd n. The random values and order vary each run.

**Viva**

- **Q: Why use `Runnable`?** A: It represents a unit of work that a thread can execute.
- **Q: Why synchronize `SharedNumber` methods?** A: To coordinate access to the shared number and its availability flags.
- **Q: Why use a `while` around `wait()`?** A: A thread checks the condition again after waking and waits again if its required value is not ready.

## Lab 9 — Swing GUI and event handling *(manual pp. 34–36)*

**Manual aim:** Build a desktop window and respond to button events.

**Project locations:** [AdminGUI.java](/home/chainsaw/Java_project/src/studentcompanion/gui/AdminGUI.java), `main()` and `createWindow()`; button creation around lines 28–32; anonymous `ActionListener`/`actionPerformed(ActionEvent)` blocks begin at line 42 and continue through the action handlers.

**Explain simply:** Swing supplies the window and controls. A button generates an event when clicked. Its registered `ActionListener` receives an `ActionEvent` in `actionPerformed()` and runs the action.

**Demonstrate:** In a graphical desktop session, run:

```sh
java -cp 'target/classes:target/dependency/*' studentcompanion.gui.AdminGUI
```

Click Add Student, enter the requested values, then click View Students and Display Performance. Exit closes the window. Add uses the same student validation and SQLite repository.

**Expected:** A window titled `Student Companion Admin` appears. Add displays `Registered <name>.` in the status label; View shows stored profiles; Display Performance shows the class average and topper, or the no-marks message when empty.

**Viva**

- **Q: What is an event?** A: An action such as clicking a button that the program can respond to.
- **Q: What does `ActionListener` do?** A: It receives button action events through `actionPerformed()`.
- **Q: What information is in `ActionEvent`?** A: It describes the action event delivered to the listener, including its source.

## Lab 10 — TCP client-server chat *(manual pp. 37–40)*

**Manual aim:** Exchange messages between a TCP server and a client using sockets and streams.

**Project locations:** [ChatServer.java](/home/chainsaw/Java_project/src/studentcompanion/chat/ChatServer.java), `main()`; [ChatClient.java](/home/chainsaw/Java_project/src/studentcompanion/chat/ChatClient.java), `main()`. The server uses `ServerSocket`, `Socket`, `BufferedReader`, and `PrintWriter`; the client connects to `ChatServer.PORT` (5000).

**Explain simply:** The server listens on a port and accepts a client socket. The socket streams carry lines in both directions. The client and server take turns; `bye` ends the conversation.

**Demonstrate:** Open two terminals in the project directory. Terminal 1:

```sh
java -cp 'target/classes:target/dependency/*' studentcompanion.chat.ChatServer
```

Terminal 2:

```sh
java -cp 'target/classes:target/dependency/*' studentcompanion.chat.ChatClient
```

Type a message in the client; the server terminal prints it and prompts `Reply:`. Type the reply in the server terminal. Continue, then type `bye` from the client.

**Expected:** Server prints `Chat server listening on 5000`; client prompts `You:`; server prints `Student: <message>` and prompts `Reply:`; client prints `Server: <reply>`. `bye` closes the connection.

**Viva**

- **Q: What is a port used for?** A: It identifies the network service endpoint the client connects to.
- **Q: What is the difference between `ServerSocket` and `Socket` here?** A: `ServerSocket` waits for a connection; `Socket` represents the connected communication link.
- **Q: What does `PrintWriter(..., true)` do?** A: It enables automatic flushing after line output.

## Lab 11 — JDBC CRUD operations *(manual pp. 41–44)*

**Manual aim:** Connect Java to a database and perform create, read, update, and delete operations.

**Project locations:** [StudentRepository.java](/home/chainsaw/Java_project/src/studentcompanion/database/StudentRepository.java): `initialize()` (table setup), `insert()` (INSERT), `findAll()`/`findByUsn()` (SELECT), `update()` (UPDATE), `delete()`/`deleteById()` (DELETE), `fillStudentFields()` (prepared values), and `readStudent()` (ResultSet row to object). Menu choices are in [Main.java](/home/chainsaw/Java_project/src/studentcompanion/Main.java), `main()` and the register/update/delete methods. [pom.xml](/home/chainsaw/Java_project/pom.xml) lists the SQLite JDBC driver.

**Explain simply:** JDBC lets Java send SQL to the database. A connection opens the database, a prepared statement runs SQL with values, and a result set reads rows. A prepared statement uses `?` placeholders so entered values are data rather than SQL commands. Try-with-resources closes JDBC objects.

**Demonstrate:** In the console menu register a new student, view all, update marks, view again, and delete the demo USN. If showing the SQL, point to the `INSERT`, `SELECT`, `UPDATE`, and `DELETE` strings in `StudentRepository`. The project uses a `students` table rather than the manual's sample `people` table.

**Expected:** Registration prints `Student registered.`; view shows the row; marks update prints `Marks updated.`; delete prints `Student deleted.` A later view omits the deleted row. Restarting the app does not erase remaining database rows.

**Viva**

- **Q: What does CRUD stand for?** A: Create, Read, Update, and Delete.
- **Q: What does `PreparedStatement` protect against?** A: It keeps entered values separate from SQL text and also allows safe parameter binding.
- **Q: What does `ResultSet.next()` do?** A: It moves to the next row and reports whether one exists.

## Lab 12 — Servlet-based Student Information Web Application *(manual pp. 45–47)*

**Manual aim:** Submit a student form to a Servlet and display the submitted details in a web page.

**Project locations:** [servlet-app/index.html](/home/chainsaw/Java_project/servlet-app/index.html), the form fields and `method="post"`; [StudentServlet.java](/home/chainsaw/Java_project/servlet-app/src/StudentServlet.java), `doPost()`, `isValidSemester()`, and `escape()`; [web.xml](/home/chainsaw/Java_project/servlet-app/WEB-INF/web.xml), the `/register` mapping.

**Explain simply:** The browser submits form fields with POST. The web server maps the URL to `StudentServlet`. `doPost()` reads values with `getParameter()` and writes the response page with a writer. This project validates the required values and escapes displayed text.

**Demonstrate:** Deploy `servlet-app` to the Tomcat version specified by your lab setup, open its registration page, submit name, USN, department, and semester, and repeat with a missing field/invalid semester. In this project's `web.xml`, the endpoint is `/register` (the manual's example uses `/student`). The project returns a summary page; this separate Lab 12 Servlet exercise does not save the form to SQLite. The integrated Student Companion browser uses its own menu/server entry point.

For Tomcat 10 on Linux, set `CATALINA_HOME` to your Tomcat folder, then compile and copy the Servlet app:

```sh
mkdir -p "$CATALINA_HOME/webapps/servlet-app/WEB-INF/classes"
javac -cp "$CATALINA_HOME/lib/servlet-api.jar" \
  -d "$CATALINA_HOME/webapps/servlet-app/WEB-INF/classes" \
  servlet-app/src/StudentServlet.java
cp servlet-app/index.html servlet-app/style.css "$CATALINA_HOME/webapps/servlet-app/"
cp servlet-app/WEB-INF/web.xml "$CATALINA_HOME/webapps/servlet-app/WEB-INF/"
"$CATALINA_HOME/bin/startup.sh"
```

Open `http://localhost:8080/servlet-app/`. Stop the integrated app first if it is already using port 8080.

**Expected:** A valid submit displays `Registration received` and the submitted values. Invalid input returns HTTP 400 and the message asking for name, USN, department, and semester 1–8.

**Viva**

- **Q: What is a Servlet?** A: A Java class run by a web server to process browser requests and produce responses.
- **Q: What does `getParameter("name")` return?** A: The form value submitted for the field named `name`.
- **Q: What is the role of `web.xml` here?** A: It maps the Servlet class to its URL pattern.

## Lab 13 — Revision, mobile app demo, MOOC certificate *(manual p. 48)*

There is no new program or new Java concept in this manual session. Use this guide to rehearse the demonstrations above, compare each run with the manual's sample output, and be ready to explain the code with the book closed. The manual separately asks you to:

1. Rerun every program from Labs 1–12 and match its sample output.
2. Attend the mobile app demo announced by the course teacher. This is an instructor/course activity; do not substitute a project screen unless the instructor says it is acceptable.
3. Submit the required MOOC certificate.
4. Complete the record book with each lab's aim, flowchart, program, and output.

**Final rehearsal:** Pick a lab at random. State its aim, point to the named source and method, explain the concept in a few sentences, draw its flow, run it, and describe the output. For labs with changing data (students, marks, random numbers), state the input you used before explaining the result.

