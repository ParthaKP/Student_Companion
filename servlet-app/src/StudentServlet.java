import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
public class StudentServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String name = request.getParameter("name");
        String usn = request.getParameter("usn");
        String department = request.getParameter("department");
        String semester = request.getParameter("semester");

        response.setContentType("text/html;charset=UTF-8");
        if (name == null || name.trim().isEmpty() || usn == null || usn.trim().isEmpty()
                || department == null || department.trim().isEmpty()
                || !isValidSemester(semester)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println(
                    "<h1>Please enter a name, USN, department, and semester from 1 to 8.</h1>");
            return;
        }

        PrintWriter out = response.getWriter();
        out.println("<!doctype html><html><head><meta charset='utf-8'>"
                + "<title>Registration received</title></head><body>");
        out.println("<h1>Registration received</h1><dl>");
        out.println("<dt>Name</dt><dd>" + escape(name) + "</dd>");
        out.println("<dt>USN</dt><dd>" + escape(usn) + "</dd>");
        out.println("<dt>Department</dt><dd>" + escape(department) + "</dd>");
        out.println("<dt>Semester</dt><dd>" + escape(semester) + "</dd>");
        out.println("</dl></body></html>");
    }

    private boolean isValidSemester(String semester) {
        return semester != null && semester.length() == 1
                && semester.charAt(0) >= '1' && semester.charAt(0) <= '8';
    }

    private String escape(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
