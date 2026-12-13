package studentcompanion;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.InetAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import studentcompanion.database.StudentRepository;
import studentcompanion.exceptions.DuplicateStudentException;
import studentcompanion.exceptions.InvalidAgeException;
import studentcompanion.exceptions.InvalidMarksException;
import studentcompanion.model.RegularStudent;
import studentcompanion.model.ScholarshipStudent;
import studentcompanion.model.Student;
import studentcompanion.threading.MathChallenge;

/** Single-process static web server and JSON API using only the Java standard library. */
public class WebApplication {
    private static final StudentRepository REPOSITORY = new StudentRepository(
            System.getProperty("studentcompanion.database", "database/student_companion.db"));

    public static void main(String[] args) throws Exception {
        REPOSITORY.initialize();
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        server.createContext("/api/", WebApplication::handleApi);
        server.createContext("/", WebApplication::serveWeb);
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("Student Companion is ready at http://localhost:" + port + "/");
        System.out.println("REST API: http://localhost:" + port + "/api/students");
    }

    private static void handleApi(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath().substring("/api".length());
            Map<String, String> query = query(exchange.getRequestURI().getRawQuery());
            if (method.equals("GET") && path.equals("/students")) {
                List<Student> students = REPOSITORY.findAll();
                String search = query.getOrDefault("q", "").toLowerCase();
                String department = query.getOrDefault("department", "");
                String semester = query.getOrDefault("semester", "");
                students.removeIf(s -> (!search.isEmpty() && !s.getName().toLowerCase().contains(search)
                        && !s.getUsn().toLowerCase().contains(search))
                        || (!department.isEmpty() && !department.equalsIgnoreCase(s.getDepartment()))
                        || (!semester.isEmpty() && !semester.equals(String.valueOf(s.getSemester()))));
                send(exchange, 200, students.stream().map(WebApplication::studentMap).toList());
            } else if (method.equals("GET") && path.matches("/students/[0-9]+")) {
                Student s = REPOSITORY.findById(id(path));
                if (s == null) error(exchange, 404, "Student not found"); else send(exchange, 200, studentMap(s));
            } else if (method.equals("POST") && path.equals("/students")) {
                Student s = student(readBody(exchange));
                new StudentService(REPOSITORY).register(s);
                send(exchange, 201, studentMap(REPOSITORY.findByUsn(s.getUsn())));
            } else if (method.equals("PUT") && path.matches("/students/[0-9]+")) {
                int id = id(path); Student old = REPOSITORY.findById(id);
                if (old == null) { error(exchange, 404, "Student not found"); return; }
                Student updated = student(readBody(exchange));
                new StudentService(REPOSITORY).update(old.getUsn(), updated);
                send(exchange, 200, studentMap(REPOSITORY.findByUsn(updated.getUsn())));
            } else if (method.equals("DELETE") && path.matches("/students/[0-9]+")) {
                if (REPOSITORY.deleteById(id(path))) send(exchange, 204, ""); else error(exchange, 404, "Student not found");
            } else if (method.equals("GET") && path.equals("/assignments")) {
                send(exchange, 200, REPOSITORY.findAssignments());
            } else if (method.equals("POST") && path.equals("/assignments")) {
                Map<String, String> body = readBody(exchange); String title = required(body, "title");
                String description = body.getOrDefault("description", ""), due = body.getOrDefault("dueDate", "");
                boolean complete = Boolean.parseBoolean(body.getOrDefault("completed", "false"));
                int newId = REPOSITORY.saveAssignment(null, title, description, due, complete);
                send(exchange, 201, Map.of("id", newId, "title", title, "description", description, "dueDate", due, "completed", complete));
            } else if (method.equals("PUT") && path.matches("/assignments/[0-9]+")) {
                Map<String, String> body = readBody(exchange); int itemId = id(path); String title = required(body, "title");
                if (REPOSITORY.findAssignments().stream().noneMatch(item -> ((Number) item.get("id")).intValue() == itemId)) {
                    error(exchange, 404, "Assignment not found"); return;
                }
                REPOSITORY.saveAssignment(itemId, title, body.getOrDefault("description", ""),
                        body.getOrDefault("dueDate", ""), Boolean.parseBoolean(body.getOrDefault("completed", "false")));
                send(exchange, 200, Map.of("id", itemId, "title", title));
            } else if (method.equals("DELETE") && path.matches("/assignments/[0-9]+")) {
                if (REPOSITORY.deleteAssignment(id(path))) send(exchange, 204, ""); else error(exchange, 404, "Assignment not found");
            } else if (method.equals("GET") && (path.equals("/dashboard") || path.equals("/reports"))) {
                send(exchange, 200, analytics());
            } else if (method.equals("GET") && path.matches("/reports/[0-9]+")) {
                Student s = REPOSITORY.findById(id(path));
                if (s == null) error(exchange, 404, "Student not found");
                else send(exchange, 200, Map.of("student", studentMap(s), "marksReport", s.getName() + ": " + s.getMarks() + "/100",
                        "attendanceReport", s.getName() + ": " + s.getAttendance() + "%", "detailsReport", s.displayProfile(true)));
            } else if (method.equals("POST") && path.equals("/math/start")) {
                MathChallenge.start(); send(exchange, 202, Map.of("message", "Java Math Challenge started. Results are printed by its worker threads."));
            } else error(exchange, 404, "API endpoint not found");
        } catch (Exception exception) {
            int status = exception instanceof DuplicateStudentException ? 409
                    : exception instanceof IllegalArgumentException || exception instanceof InvalidAgeException
                    || exception instanceof InvalidMarksException ? 400 : 500;
            error(exchange, status, exception.getMessage() == null ? "Request failed" : exception.getMessage());
        }
    }

    private static Map<String, Object> analytics() throws SQLException {
        List<Student> students = REPOSITORY.findAll();
        double average = students.stream().mapToInt(Student::getMarks).average().orElse(0);
        Student topper = students.stream().max(Comparator.comparingInt(Student::getMarks)).orElse(null);
        List<Map<String, Object>> above = students.stream().filter(s -> s.getMarks() > average).map(WebApplication::studentMap).toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalStudents", students.size()); result.put("totalAssignments", REPOSITORY.findAssignments().size());
        result.put("averageMarks", average); result.put("topper", topper == null ? null : studentMap(topper));
        result.put("aboveAverage", above); result.put("students", students.stream().map(WebApplication::studentMap).toList());
        result.put("assignments", REPOSITORY.findAssignments()); return result;
    }
    private static Student student(Map<String, String> b) {
        String type=b.getOrDefault("studentType",b.getOrDefault("type","Regular")); int sid=parseInt(b,"id",0);
        String name=required(b,"name"),usn=required(b,"usn"),department=b.getOrDefault("department","");
        int semester=parseInt(b,"semester",1),age=parseInt(b,"age",18),marks=parseInt(b,"marks",0),attendance=parseInt(b,"attendance",0);
        if(type.equalsIgnoreCase("Scholarship"))return new ScholarshipStudent(sid,name,usn,department,semester,b.getOrDefault("email",""),age,marks,attendance);
        return new RegularStudent(sid,name,usn,department,semester,b.getOrDefault("email",""),age,marks,attendance);
    }
    private static Map<String,Object> studentMap(Student s){Map<String,Object> m=new LinkedHashMap<>();m.put("id",s.getId());m.put("name",s.getName());m.put("usn",s.getUsn());m.put("department",s.getDepartment());m.put("semester",s.getSemester());m.put("email",s.getEmail());m.put("age",s.getAge());m.put("marks",s.getMarks());m.put("attendance",s.getAttendance());m.put("studentType",s.getStudentType());return m;}
    private static int id(String path){return Integer.parseInt(path.substring(path.lastIndexOf('/')+1));}
    private static int parseInt(Map<String,String> body,String key,int fallback){try{return body.containsKey(key)?Integer.parseInt(body.get(key)):fallback;}catch(NumberFormatException e){throw new IllegalArgumentException(key+" must be a whole number");}}
    private static String required(Map<String,String> body,String key){String value=body.getOrDefault(key,"").trim();if(value.isEmpty())throw new IllegalArgumentException(key+" is required");return value;}
    private static Map<String,String> readBody(HttpExchange x)throws IOException{return parseFlatJson(new String(x.getRequestBody().readAllBytes(),StandardCharsets.UTF_8));}
    private static Map<String,String> parseFlatJson(String source){Map<String,String> result=new LinkedHashMap<>();int i=skip(source,0);if(i>=source.length()||source.charAt(i++)!='{')throw new IllegalArgumentException("Expected a JSON object");while(true){i=skip(source,i);if(i<source.length()&&source.charAt(i)=='}')return result;if(i>=source.length()||source.charAt(i)!='\"')throw new IllegalArgumentException("Invalid JSON property");Parsed key=string(source,i);i=skip(source,key.next);if(i>=source.length()||source.charAt(i++)!=':')throw new IllegalArgumentException("Invalid JSON property");i=skip(source,i);Parsed value;if(i<source.length()&&source.charAt(i)=='\"')value=string(source,i);else{int start=i;while(i<source.length()&&source.charAt(i)!=','&&source.charAt(i)!='}')i++;value=new Parsed(source.substring(start,i).trim(),i);}result.put(key.value,value.value);i=skip(source,value.next);if(i<source.length()&&source.charAt(i)==','){i++;continue;}if(i<source.length()&&source.charAt(i)=='}')return result;throw new IllegalArgumentException("Invalid JSON object");}}
    private record Parsed(String value,int next){}
    private static Parsed string(String s,int start){StringBuilder out=new StringBuilder();int i=start+1;while(i<s.length()){char c=s.charAt(i++);if(c=='\"')return new Parsed(out.toString(),i);if(c=='\\'&&i<s.length()){char e=s.charAt(i++);switch(e){case 'n'->out.append('\n');case 'r'->out.append('\r');case 't'->out.append('\t');case 'b'->out.append('\b');case 'f'->out.append('\f');case 'u'->{if(i+4>s.length())throw new IllegalArgumentException("Invalid JSON escape");out.append((char)Integer.parseInt(s.substring(i,i+4),16));i+=4;}default->out.append(e);}}else out.append(c);}throw new IllegalArgumentException("Unterminated JSON string");}
    private static int skip(String s,int i){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;return i;}
    private static Map<String,String> query(String raw){Map<String,String> values=new LinkedHashMap<>();if(raw!=null)for(String part:raw.split("&")){String[] pair=part.split("=",2);values.put(URLDecoder.decode(pair[0],StandardCharsets.UTF_8),pair.length>1?URLDecoder.decode(pair[1],StandardCharsets.UTF_8):"");}return values;}
    private static void serveWeb(HttpExchange x)throws IOException{Path root=Path.of("web").toAbsolutePath().normalize();String requested=x.getRequestURI().getPath();if(requested.equals("/"))requested="/index.html";Path file=root.resolve(requested.substring(1)).normalize();if(!file.startsWith(root)||!Files.isRegularFile(file)){byte[] missing="Not found".getBytes(StandardCharsets.UTF_8);x.sendResponseHeaders(404,missing.length);x.getResponseBody().write(missing);x.close();return;}String name=file.getFileName().toString();String type=name.endsWith(".html")?"text/html":name.endsWith(".css")?"text/css":name.endsWith(".js")?"text/javascript":"application/octet-stream";x.getResponseHeaders().set("Content-Type",type+"; charset=UTF-8");byte[] bytes=Files.readAllBytes(file);x.sendResponseHeaders(200,bytes.length);x.getResponseBody().write(bytes);x.close();}
    private static void error(HttpExchange x,int status,String message)throws IOException{send(x,status,Map.of("error",message));}
    private static void send(HttpExchange x,int status,Object value)throws IOException{if(status==204){x.sendResponseHeaders(status,-1);x.close();return;}byte[] body=json(value).getBytes(StandardCharsets.UTF_8);x.getResponseHeaders().set("Content-Type","application/json; charset=UTF-8");x.getResponseHeaders().set("Cache-Control","no-store");x.sendResponseHeaders(status,body.length);x.getResponseBody().write(body);x.close();}
    private static String json(Object value){if(value==null)return "null";if(value instanceof String s)return "\""+escape(s)+"\"";if(value instanceof Number||value instanceof Boolean)return value.toString();if(value instanceof Student s)return json(studentMap(s));if(value instanceof Map<?,?> map){List<String> items=new ArrayList<>();map.forEach((k,v)->items.add(json(k.toString())+":"+json(v)));return "{"+String.join(",",items)+"}";}if(value instanceof Iterable<?> list){List<String> items=new ArrayList<>();list.forEach(v->items.add(json(v)));return "["+String.join(",",items)+"]";}return json(value.toString());}
    private static String escape(String value){StringBuilder s=new StringBuilder();for(char c:value.toCharArray()){if(c=='\"'||c=='\\')s.append('\\').append(c);else if(c<32)s.append(String.format("\\u%04x",(int)c));else s.append(c);}return s.toString();}
}
