import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.*;
import java.sql.*;

@WebServlet("/buspass")
public class BusPassServlet extends HttpServlet {

    static final String URL  = "jdbc:mysql://localhost:3306/buspass_db";
    static final String USER = "root";
    static final String PASS = "Pavi@1823";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if      ("deleteStudent".equals(action)) deleteStudent(request, response);
        else if ("editStudent".equals(action))   showEditStudentForm(request, response);
        else if ("viewPasses".equals(action))    viewPasses(request, response);
        else if ("editPass".equals(action))      showEditPassForm(request, response);
        else if ("deletePass".equals(action))    deletePass(request, response);
        else                                      showStudents(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if      ("addStudent".equals(action))    addStudent(request, response);
        else if ("updateStudent".equals(action)) updateStudent(request, response);
        else if ("addPass".equals(action))       addPass(request, response);
        else if ("updatePass".equals(action))    updatePass(request, response);
    }

    void showStudents(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String msg   = request.getParameter("msg");
        String error = request.getParameter("error");
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Bus Pass System</title><style>");
        out.println("body{font-family:Arial,sans-serif;padding:0;margin:0;background:#f0f4f8;}");
        out.println(".topbar{background:#1e40af;color:white;padding:16px 30px;font-size:22px;font-weight:bold;}");
        out.println(".container{padding:30px;}");
        out.println(".card{background:white;padding:24px;border-radius:12px;margin-bottom:24px;box-shadow:0 2px 8px rgba(0,0,0,0.08);}");
        out.println("h3{color:#1e40af;margin-top:0;}");
        out.println("table{width:100%;border-collapse:collapse;}");
        out.println("th{background:#1e40af;color:white;padding:12px;text-align:left;}");
        out.println("td{padding:10px;border-bottom:1px solid #e2e8f0;}");
        out.println("input,select{padding:8px;border:1px solid #ccc;border-radius:6px;margin:4px;width:160px;}");
        out.println("button,.btn{padding:9px 18px;border:none;border-radius:6px;cursor:pointer;color:white;text-decoration:none;font-size:13px;display:inline-block;margin:2px;font-weight:bold;}");
        out.println(".bb{background:#1e40af;}.bg{background:#16a34a;}.br{background:#dc2626;}.bo{background:#ea580c;}.bp{background:#7c3aed;}");
        out.println(".ok{color:green;font-weight:bold;background:#dcfce7;padding:10px;border-radius:6px;}");
        out.println(".err{color:red;font-weight:bold;background:#fee2e2;padding:10px;border-radius:6px;}");
        out.println("</style></head><body>");
        out.println("<div class='topbar'>Bus Pass Management System</div>");
        out.println("<div class='container'>");
        if (msg   != null) out.println("<p class='ok'>Success: " + msg + "</p><br/>");
        if (error != null) out.println("<p class='err'>Error: " + error + "</p><br/>");
        out.println("<div class='card'><h3>Add New Student</h3>");
        out.println("<form method='post' action='buspass'>");
        out.println("<input type='hidden' name='action' value='addStudent'/>");
        out.println("<input type='text'  name='name'    placeholder='Full Name'  required/>");
        out.println("<input type='email' name='email'   placeholder='Email'      required/>");
        out.println("<input type='tel'   name='phone'   placeholder='Phone'      required/>");
        out.println("<input type='text'  name='address' placeholder='Address'    required/>");
        out.println("<button type='submit' class='bg'>Add Student</button>");
        out.println("</form></div>");
        out.println("<div class='card'><h3>All Students</h3>");
        out.println("<table><tr><th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th>Address</th><th>Actions</th></tr>");
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM students ORDER BY id DESC");
             ResultSet rs = ps.executeQuery()) {
            boolean found = false;
            while (rs.next()) {
                found = true;
                int id = rs.getInt("id");
                out.println("<tr>");
                out.println("<td>" + id + "</td>");
                out.println("<td><strong>" + rs.getString("name") + "</strong></td>");
                out.println("<td>" + rs.getString("email") + "</td>");
                out.println("<td>" + rs.getString("phone") + "</td>");
                out.println("<td>" + rs.getString("address") + "</td>");
                out.println("<td>");
                out.println("<a href='buspass?action=viewPasses&studentId=" + id + "' class='btn bp'>Passes</a>");
                out.println("<a href='buspass?action=editStudent&id=" + id + "' class='btn bo'>Edit</a>");
                out.println("<a href='buspass?action=deleteStudent&id=" + id + "' onclick=\"return confirm('Delete student and all passes?')\" class='btn br'>Delete</a>");
                out.println("</td></tr>");
            }
            if (!found) out.println("<tr><td colspan='6' style='text-align:center;color:gray;padding:20px;'>No students yet.</td></tr>");
        } catch (SQLException e) {
            out.println("<tr><td colspan='6' style='color:red;'>Error: " + e.getMessage() + "</td></tr>");
        }
        out.println("</table></div></div></body></html>");
    }

    void addStudent(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO students (name,email,phone,address) VALUES (?,?,?,?)")) {
            ps.setString(1, request.getParameter("name"));
            ps.setString(2, request.getParameter("email"));
            ps.setString(3, request.getParameter("phone"));
            ps.setString(4, request.getParameter("address"));
            ps.executeUpdate();
            response.sendRedirect("buspass?msg=Student+added");
        } catch (SQLException e) {
            response.sendRedirect("buspass?error=" + e.getMessage());
        }
    }

    void showEditStudentForm(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Edit Student</title><style>");
        out.println("body{font-family:Arial,sans-serif;padding:30px;background:#f0f4f8;}");
        out.println("h2{color:#1e40af;} a{color:#1e40af;display:inline-block;margin-bottom:16px;}");
        out.println(".card{background:white;padding:24px;border-radius:12px;max-width:500px;box-shadow:0 2px 8px rgba(0,0,0,0.08);}");
        out.println("label{display:block;margin-top:12px;font-weight:bold;}");
        out.println("input{width:100%;padding:9px;border:1px solid #ccc;border-radius:6px;margin-top:4px;box-sizing:border-box;}");
        out.println("button{margin-top:16px;padding:10px 24px;background:#ea580c;border:none;border-radius:6px;color:white;cursor:pointer;font-weight:bold;}");
        out.println("</style></head><body>");
        out.println("<h2>Edit Student</h2><a href='buspass'>Back</a>");
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM students WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                out.println("<div class='card'><form method='post' action='buspass'>");
                out.println("<input type='hidden' name='action' value='updateStudent'/>");
                out.println("<input type='hidden' name='id' value='" + id + "'/>");
                out.println("<label>Name</label><input type='text' name='name' value='" + rs.getString("name") + "' required/>");
                out.println("<label>Email</label><input type='email' name='email' value='" + rs.getString("email") + "' required/>");
                out.println("<label>Phone</label><input type='tel' name='phone' value='" + rs.getString("phone") + "' required/>");
                out.println("<label>Address</label><input type='text' name='address' value='" + rs.getString("address") + "' required/>");
                out.println("<button type='submit'>Update Student</button>");
                out.println("</form></div>");
            }
        } catch (SQLException e) {
            out.println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
        }
        out.println("</body></html>");
    }

    void updateStudent(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE students SET name=?,email=?,phone=?,address=? WHERE id=?")) {
            ps.setString(1, request.getParameter("name"));
            ps.setString(2, request.getParameter("email"));
            ps.setString(3, request.getParameter("phone"));
            ps.setString(4, request.getParameter("address"));
            ps.setInt(5, id);
            ps.executeUpdate();
            response.sendRedirect("buspass?msg=Student+updated");
        } catch (SQLException e) {
            response.sendRedirect("buspass?error=" + e.getMessage());
        }
    }

    void deleteStudent(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM students WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            response.sendRedirect("buspass?msg=Student+deleted");
        } catch (SQLException e) {
            response.sendRedirect("buspass?error=" + e.getMessage());
        }
    }

    void viewPasses(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int studentId = Integer.parseInt(request.getParameter("studentId"));
        String msg    = request.getParameter("msg");
        String error  = request.getParameter("error");
        String studentName = "Student";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT name FROM students WHERE id=?")) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) studentName = rs.getString("name");
        } catch (SQLException ignored) {}
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Bus Passes</title><style>");
        out.println("body{font-family:Arial,sans-serif;padding:0;margin:0;background:#f0f4f8;}");
        out.println(".topbar{background:#7c3aed;color:white;padding:16px 30px;font-size:20px;font-weight:bold;}");
        out.println(".container{padding:30px;}");
        out.println(".card{background:white;padding:24px;border-radius:12px;margin-bottom:24px;box-shadow:0 2px 8px rgba(0,0,0,0.08);}");
        out.println("h3{color:#7c3aed;margin-top:0;}");
        out.println("table{width:100%;border-collapse:collapse;}");
        out.println("th{background:#7c3aed;color:white;padding:12px;text-align:left;}");
        out.println("td{padding:10px;border-bottom:1px solid #e2e8f0;}");
        out.println("input,select{padding:8px;border:1px solid #ccc;border-radius:6px;margin:4px;width:150px;}");
        out.println("button,.btn{padding:9px 18px;border:none;border-radius:6px;cursor:pointer;color:white;text-decoration:none;font-size:13px;display:inline-block;margin:2px;font-weight:bold;}");
        out.println(".bb{background:#1e40af;}.bg{background:#16a34a;}.br{background:#dc2626;}.bo{background:#ea580c;}.bp{background:#7c3aed;}");
        out.println(".ACTIVE{color:green;font-weight:bold;}.CANCELLED{color:red;font-weight:bold;}.EXPIRED{color:orange;font-weight:bold;}");
        out.println(".ok{color:green;font-weight:bold;background:#dcfce7;padding:10px;border-radius:6px;}");
        out.println(".err{color:red;font-weight:bold;background:#fee2e2;padding:10px;border-radius:6px;}");
        out.println("</style></head><body>");
        out.println("<div class='topbar'>Bus Passes - " + studentName + "</div>");
        out.println("<div class='container'>");
        out.println("<a href='buspass' class='btn bb'>Back to Students</a><br/><br/>");
        if (msg   != null) out.println("<p class='ok'>Success: " + msg + "</p><br/>");
        if (error != null) out.println("<p class='err'>Error: " + error + "</p><br/>");
        out.println("<div class='card'><h3>Issue New Bus Pass</h3>");
        out.println("<form method='post' action='buspass'>");
        out.println("<input type='hidden' name='action' value='addPass'/>");
        out.println("<input type='hidden' name='studentId' value='" + studentId + "'/>");
        out.println("Route: <input type='text' name='route' placeholder='e.g. Route 21A' required/>");
        out.println("From: <input type='text' name='from_stop' placeholder='From Stop' required/>");
        out.println("To: <input type='text' name='to_stop' placeholder='To Stop' required/>");
        out.println("Type: <select name='pass_type'><option>Monthly</option><option>Quarterly</option><option>Yearly</option></select>");
        out.println("Start: <input type='date' name='start_date' required/>");
        out.println("End: <input type='date' name='end_date' required/>");
        out.println("Fare Rs: <input type='number' name='fare' placeholder='450' step='0.01' min='0' max='99999' required/>");
        out.println("<br/><br/><button type='submit' class='bg'>Issue Pass</button>");
        out.println("</form></div>");
        out.println("<div class='card'><h3>All Passes for " + studentName + "</h3>");
        out.println("<table><tr><th>ID</th><th>Route</th><th>From</th><th>To</th><th>Type</th><th>Start</th><th>End</th><th>Fare</th><th>Status</th><th>Actions</th></tr>");
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM bus_passes WHERE student_id=? ORDER BY pass_id DESC")) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            boolean found = false;
            while (rs.next()) {
                found = true;
                int passId = rs.getInt("pass_id");
                String status = rs.getString("status");
                out.println("<tr>");
                out.println("<td>" + passId + "</td>");
                out.println("<td><strong>" + rs.getString("route") + "</strong></td>");
                out.println("<td>" + rs.getString("from_stop") + "</td>");
                out.println("<td>" + rs.getString("to_stop") + "</td>");
                out.println("<td>" + rs.getString("pass_type") + "</td>");
                out.println("<td>" + rs.getString("start_date") + "</td>");
                out.println("<td>" + rs.getString("end_date") + "</td>");
                out.println("<td>Rs." + rs.getDouble("fare") + "</td>");
                out.println("<td><span class='" + status + "'>" + status + "</span></td>");
                out.println("<td>");
                out.println("<a href='buspass?action=editPass&passId=" + passId + "&studentId=" + studentId + "' class='btn bo'>Edit</a>");
                out.println("<a href='buspass?action=deletePass&passId=" + passId + "&studentId=" + studentId + "' onclick=\"return confirm('Delete this pass?')\" class='btn br'>Delete</a>");
                out.println("</td></tr>");
            }
            if (!found) out.println("<tr><td colspan='10' style='text-align:center;color:gray;padding:20px;'>No passes yet.</td></tr>");
        } catch (SQLException e) {
            out.println("<tr><td colspan='10' style='color:red;'>Error: " + e.getMessage() + "</td></tr>");
        }
        out.println("</table></div></div></body></html>");
    }

    void addPass(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int studentId = Integer.parseInt(request.getParameter("studentId"));
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO bus_passes (student_id,route,from_stop,to_stop,pass_type,start_date,end_date,fare) VALUES (?,?,?,?,?,?,?,?)")) {
            ps.setInt(1, studentId);
            ps.setString(2, request.getParameter("route"));
            ps.setString(3, request.getParameter("from_stop"));
            ps.setString(4, request.getParameter("to_stop"));
            ps.setString(5, request.getParameter("pass_type"));
            ps.setString(6, request.getParameter("start_date"));
            ps.setString(7, request.getParameter("end_date"));
            ps.setDouble(8, Double.parseDouble(request.getParameter("fare")));
            ps.executeUpdate();
            response.sendRedirect("buspass?action=viewPasses&studentId=" + studentId + "&msg=Pass+issued");
        } catch (SQLException e) {
            response.sendRedirect("buspass?action=viewPasses&studentId=" + studentId + "&error=" + e.getMessage());
        }
    }

    void showEditPassForm(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int passId    = Integer.parseInt(request.getParameter("passId"));
        int studentId = Integer.parseInt(request.getParameter("studentId"));
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Edit Pass</title><style>");
        out.println("body{font-family:Arial,sans-serif;padding:30px;background:#f0f4f8;}");
        out.println("h2{color:#7c3aed;} a{color:#7c3aed;display:inline-block;margin-bottom:16px;}");
        out.println(".card{background:white;padding:24px;border-radius:12px;max-width:500px;box-shadow:0 2px 8px rgba(0,0,0,0.08);}");
        out.println("label{display:block;margin-top:12px;font-weight:bold;}");
        out.println("input,select{width:100%;padding:9px;border:1px solid #ccc;border-radius:6px;margin-top:4px;box-sizing:border-box;}");
        out.println("button{margin-top:16px;padding:10px 24px;background:#7c3aed;border:none;border-radius:6px;color:white;cursor:pointer;font-weight:bold;}");
        out.println("</style></head><body>");
        out.println("<h2>Edit Bus Pass</h2>");
        out.println("<a href='buspass?action=viewPasses&studentId=" + studentId + "'>Back to Passes</a>");
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM bus_passes WHERE pass_id=?")) {
            ps.setInt(1, passId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                out.println("<div class='card'><form method='post' action='buspass'>");
                out.println("<input type='hidden' name='action' value='updatePass'/>");
                out.println("<input type='hidden' name='passId' value='" + passId + "'/>");
                out.println("<input type='hidden' name='studentId' value='" + studentId + "'/>");
                out.println("<label>Route</label><input type='text' name='route' value='" + rs.getString("route") + "' required/>");
                out.println("<label>From Stop</label><input type='text' name='from_stop' value='" + rs.getString("from_stop") + "' required/>");
                out.println("<label>To Stop</label><input type='text' name='to_stop' value='" + rs.getString("to_stop") + "' required/>");
                out.println("<label>Pass Type</label><select name='pass_type'>");
                for (String t : new String[]{"Monthly","Quarterly","Yearly"}) {
                    out.println("<option" + (t.equals(rs.getString("pass_type")) ? " selected" : "") + ">" + t + "</option>");
                }
                out.println("</select>");
                out.println("<label>Start Date</label><input type='date' name='start_date' value='" + rs.getString("start_date") + "' required/>");
                out.println("<label>End Date</label><input type='date' name='end_date' value='" + rs.getString("end_date") + "' required/>");
                out.println("<label>Fare (Rs.)</label><input type='number' name='fare' value='" + rs.getDouble("fare") + "' step='0.01' min='0' max='99999' required/>");
                out.println("<label>Status</label><select name='status'>");
                for (String s : new String[]{"ACTIVE","CANCELLED","EXPIRED"}) {
                    out.println("<option" + (s.equals(rs.getString("status")) ? " selected" : "") + ">" + s + "</option>");
                }
                out.println("</select>");
                out.println("<button type='submit'>Update Pass</button>");
                out.println("</form></div>");
            }
        } catch (SQLException e) {
            out.println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
        }
        out.println("</body></html>");
    }

    void updatePass(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int passId    = Integer.parseInt(request.getParameter("passId"));
        int studentId = Integer.parseInt(request.getParameter("studentId"));
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "UPDATE bus_passes SET route=?,from_stop=?,to_stop=?,pass_type=?,start_date=?,end_date=?,fare=?,status=? WHERE pass_id=?")) {
            ps.setString(1, request.getParameter("route"));
            ps.setString(2, request.getParameter("from_stop"));
            ps.setString(3, request.getParameter("to_stop"));
            ps.setString(4, request.getParameter("pass_type"));
            ps.setString(5, request.getParameter("start_date"));
            ps.setString(6, request.getParameter("end_date"));
            ps.setDouble(7, Double.parseDouble(request.getParameter("fare")));
            ps.setString(8, request.getParameter("status"));
            ps.setInt(9,    passId);
            ps.executeUpdate();
            response.sendRedirect("buspass?action=viewPasses&studentId=" + studentId + "&msg=Pass+updated");
        } catch (SQLException e) {
            response.sendRedirect("buspass?action=viewPasses&studentId=" + studentId + "&error=" + e.getMessage());
        }
    }

    void deletePass(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int passId    = Integer.parseInt(request.getParameter("passId"));
        int studentId = Integer.parseInt(request.getParameter("studentId"));
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM bus_passes WHERE pass_id=?")) {
            ps.setInt(1, passId);
            ps.executeUpdate();
            response.sendRedirect("buspass?action=viewPasses&studentId=" + studentId + "&msg=Pass+deleted");
        } catch (SQLException e) {
            response.sendRedirect("buspass?action=viewPasses&studentId=" + studentId + "&error=" + e.getMessage());
        }
    }

    Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver not found!");
        }
    }
}