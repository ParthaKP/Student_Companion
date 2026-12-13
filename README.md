# Student Companion

A beginner friendly Java 21 project demonstrating the 12 1BAIL306 laboratory topics through one student record model. Maven compiles the application and supplies the SQLite JDBC driver. The browser application serves the HTML, CSS, and JavaScript interface alongside a JSON HTTP API backed by SQLite. The Swing app, TCP chat clients, and Lab 12 Servlet registration exercise remain available as separate lab entry points.

## Objectives and features

- Register, list, search, sort, update, and delete students in SQLite.
- Store marks with each profile and show average, above average students, and class topper.
- Demonstrate regular and scholarship students and interchangeable reports; the selected type is saved and restored from SQLite.
- Run a 10 number even square / odd cube challenge using three threads.
- Provide a Swing administration window and TCP client/server chat.
- Provide a responsive browser dashboard connected to the same SQLite database as Java.
- Create, view, search, filter, edit, and delete browser student records; manage assignments and view reports and analytics.

## Requirements

- JDK 21 or later and Maven 3.6.3 or later.
- Maven downloads the Xerial SQLite JDBC driver declared in `pom.xml`.
- Apache Tomcat 10.1+ for the Servlet module (Jakarta Servlet API).
- A browser. No web framework or JavaScript framework is used.

## Structure

```text
src/studentcompanion/         Shared model, validation, collection, analytics, JDBC, GUI, chat, threads
servlet-app/                  Independent Tomcat Servlet example
web/                          Responsive multi-screen browser interface
database/                     SQLite database is created here at runtime
pom.xml                       Java 21 build and SQLite JDBC dependency
```

## Build and run

Start the integrated browser application with:

```sh
./run.sh
```

On Windows use `run.bat` to launch the console application. The first Maven build downloads the JDBC driver. To launch the console menu directly after compiling, use `java -cp "target/classes:target/dependency/*" studentcompanion.Main`. The SQLite file `database/student_companion.db` is created on first run and persists between runs. JDBC uses prepared statements for user supplied values. Lab 1's direct compiler path also works: `javac --release 21 -d out $(find src -name '*.java')`; Maven supplies the external JDBC driver at runtime.

Lab 1 also introduces Git. To track a fresh copy of the project, use `git init`, `git add .`, `git commit -m "Initial Student Companion project"`, and `git log --oneline`.

Run standalone components after building:

```sh
java -cp "target/classes:target/dependency/*" studentcompanion.chat.ChatServer
java -cp "target/classes:target/dependency/*" studentcompanion.chat.ChatClient
java -cp "target/classes:target/dependency/*" studentcompanion.gui.AdminGUI
```

Start the server before the client. Chat ends when either participant enters `bye`. Swing buttons call the shared SQLite repository; run it in a graphical desktop session.

## Integrated web application

Run the full application from the project directory:

```sh
./run.sh
```

The script compiles the Java sources, resolves SQLite JDBC, initializes the existing database without deleting records, and starts the UI and API on `http://localhost:8080/`. Set `PORT=8090 ./run.sh` to use another port. Open the printed URL in a browser; the app binds to loopback for local access. The browser dashboard uses Fetch and JSON requests to the Java server. It does not use sample records or browser storage.

The browser's student directory supports search, department and semester filters, profile viewing, add, edit, and delete. Marks are stored with the student profile. Assignments, completion state, reports, dashboard metrics, and class performance charts use live SQLite data. Changes are validated by the existing `StudentService` and persisted through the JDBC repository. New databases gain an assignments table using `CREATE TABLE IF NOT EXISTS`; existing student rows are retained.

API routes include `GET/POST /api/students`, `GET/PUT/DELETE /api/students/{id}`, `GET/POST /api/assignments`, `PUT/DELETE /api/assignments/{id}`, `GET /api/dashboard`, `GET /api/reports`, `GET /api/reports/{id}`, and `POST /api/math/start`. The UI and API share one origin, so CORS is not needed. The Java Math Challenge button starts the existing Java worker threads. The browser chat preview keeps the TCP chat lab instructions; use the Java chat server and client entry points in separate terminals for socket chat. The standalone Servlet registration exercise remains under `servlet-app/` and demonstrates Lab 12 separately.

The interface is plain HTML, CSS, and JavaScript with no UI framework. Its previous navigation check remains available by opening `web/index.html?verify-nav=1` directly; use the integrated server URL for live SQLite data.

## Servlet deployment

Compile `servlet-app/src/StudentServlet.java` with Tomcat's Servlet API, for example `mkdir -p servlet-app/WEB-INF/classes && javac -cp "$CATALINA_HOME/lib/servlet-api.jar" -d servlet-app/WEB-INF/classes servlet-app/src/StudentServlet.java`. Deploy the browser shell and Servlet as two small Tomcat applications so their relative registration and return links resolve:

```sh
mkdir -p "$CATALINA_HOME/webapps/web"
cp -r web/. "$CATALINA_HOME/webapps/web/"
mkdir -p "$CATALINA_HOME/webapps/servlet-app/WEB-INF"
cp servlet-app/index.html servlet-app/style.css "$CATALINA_HOME/webapps/servlet-app/"
cp servlet-app/WEB-INF/web.xml "$CATALINA_HOME/webapps/servlet-app/WEB-INF/"
mkdir -p "$CATALINA_HOME/webapps/servlet-app/WEB-INF/classes"
cp -r servlet-app/WEB-INF/classes/. "$CATALINA_HOME/webapps/servlet-app/WEB-INF/classes/"
```

Start Tomcat, open `/web/`, and use the registration link to reach `/servlet-app/`. `web.xml` maps the form POST to `/register` within the Servlet application. The Servlet validates and renders submitted values; this follows Lab 12's form-to-response task and does not persist data. For Tomcat 9, the package is `javax.servlet` and source changes are required.

## Sample demonstration

Register `Asha Rao`, USN `1BAIL30601`, semester `3`, age `20`, marks `86`, and attendance `95` as a scholarship student. Add a second profile with marks `72`; analytics show average `79`, above-average names, and Asha as topper. Choose menu option 10 to demonstrate Lab 4 exception handling. Run the challenge to see even numbers squared and odd numbers cubed. Start the chat server and client in two terminals, exchange messages, then type `bye`.

## Lab concept guide

See [LAB_CONCEPT_MAPPING.md](LAB_CONCEPT_MAPPING.md) for the lab-by-lab class, method, feature, and practical demonstration mapping.

For the Lab 13 revision practical, see [LAB13_PRACTICAL_GUIDE.md](LAB13_PRACTICAL_GUIDE.md) for each lab's explanation, source locations, live demonstration steps, expected output, and viva questions.

## Common issues

- Maven dependency resolution fails: check network access to Maven Central, then rerun `mvn compile dependency:copy-dependencies`.
- `Address already in use`: stop another chat server or change the port in `ChatServer` and `ChatClient` together.
- Swing window does not open on a server: run in a desktop session with a display.
- Servlet class not found: verify the compiled class path and `web.xml` mapping, then restart/redeploy the Tomcat application.
- JDK release error: use JDK 21+ and compile with `--release 21`.
