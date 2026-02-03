package com.courseregistration;

import com.courseregistration.dao.CourseDAO;
import com.courseregistration.dao.EnrollmentDAO;
import com.courseregistration.dao.StudentDAO;
import com.courseregistration.model.Course;
import com.courseregistration.model.Enrollment;
import com.courseregistration.model.Student;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors; // Added for filtering

public class WebServer {
    private static StudentDAO studentDAO = new StudentDAO();
    private static CourseDAO courseDAO = new CourseDAO();
    private static EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Public Routes
        server.createContext("/", new LoginHandler());
        server.createContext("/register", new RegisterHandler());

        // Student Routes
        server.createContext("/dashboard", new StudentDashboardHandler());
        server.createContext("/enroll", new EnrollHandler());
        server.createContext("/unenroll", new UnenrollHandler());

        // Admin Routes
        server.createContext("/admin", new AdminLoginHandler());
        server.createContext("/admin/dashboard", new AdminDashboardHandler());
        server.createContext("/admin/add-course", new AdminAddCourseHandler());
        server.createContext("/admin/delete-course", new AdminDeleteCourseHandler());
        server.createContext("/admin/update-course", new AdminUpdateCourseHandler()); // New
        server.createContext("/admin/enrollments", new AdminEnrollmentsHandler()); // New

        server.setExecutor(null);
        System.out.println("Server started on http://localhost:" + port);
        server.start();
    }

    // --- CSS & Styles ---
    private static final String CSS = "<meta charset='UTF-8'>" + // Meta Tag Added
            "<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css'>" + // FontAwesome
            "<style>" +
            ":root { --primary: #4f46e5; --bg: #f3f4f6; --surface: #ffffff; --text: #1f2937; --text-light: #6b7280; --border: #e5e7eb; --danger: #ef4444; --success: #10b981; }"
            +
            "body { font-family: 'Inter', -apple-system, sans-serif; background-color: var(--bg); color: var(--text); margin: 0; padding: 0; }"
            +
            ".container { max-width: 1200px; margin: 0 auto; padding: 0 20px; }" +

            // Clean Auth Cards
            ".auth-wrapper { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #e0e7ff 0%, #f3f4f6 100%); }"
            +
            ".card { background: var(--surface); padding: 2.5rem; border-radius: 16px; box-shadow: 0 10px 25px -5px rgba(0,0,0,0.1); width: 100%; max-width: 400px; }"
            +
            ".card h1 { margin-top: 0; color: var(--primary); font-size: 1.8rem; text-align: center; margin-bottom: 2rem; }"
            +
            ".form-group { margin-bottom: 1.25rem; }" +
            "label { display: block; font-size: 0.875rem; font-weight: 500; margin-bottom: 0.5rem; color: var(--text-light); }"
            +
            "input { width: 100%; padding: 0.75rem; border: 1px solid var(--border); border-radius: 8px; font-size: 1rem; box-sizing: border-box; transition: 0.2s; }"
            +
            "input:focus { outline: none; border-color: var(--primary); box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.1); }"
            +
            ".btn { width: 100%; background: var(--primary); color: white; padding: 0.75rem; border: none; border-radius: 8px; font-size: 1rem; font-weight: 600; cursor: pointer; transition: 0.2s; text-decoration: none; display: inline-block; text-align: center; box-sizing: border-box; }"
            +
            ".btn:hover { background: #4338ca; }" +
            ".btn-outline { background: transparent; border: 1px solid var(--primary); color: var(--primary); }" +
            ".btn-outline:hover { background: #e0e7ff; }" +
            ".btn-danger { background: var(--danger); }" +
            ".btn-danger:hover { background: #dc2626; }" +

            // Navbar
            ".navbar { background: var(--surface); border-bottom: 1px solid var(--border); padding: 1rem 0; box-shadow: 0 1px 2px 0 rgba(0,0,0,0.05); }"
            +
            ".nav-content { display: flex; justify-content: space-between; align-items: center; }" +
            ".brand { font-size: 1.5rem; font-weight: 800; color: var(--primary); text-decoration: none; }" +
            ".nav-links { display: flex; gap: 1rem; align-items: center; }" +
            ".role-badge { background: #dbeafe; color: #1e40af; padding: 0.25rem 0.75rem; border-radius: 99px; font-size: 0.75rem; font-weight: 700; text-transform: uppercase; }"
            +
            ".role-admin { background: #fce7f3; color: #9d174d; }" +

            // Dashboard
            ".stats-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 1.5rem; margin: 2rem 0; }" +
            ".stat-card { background: white; padding: 1.5rem; border-radius: 12px; border: 1px solid var(--border); }" +
            ".stat-value { font-size: 2rem; font-weight: 700; color: var(--text); }" +
            ".stat-label { color: var(--text-light); font-size: 0.875rem; font-weight: 500; }" +

            ".grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 1.5rem; }" +
            ".course-card { background: white; border: 1px solid var(--border); border-radius: 12px; padding: 1.5rem; transition: transform 0.2s; position: relative; }"
            +
            ".course-card:hover { transform: translateY(-2px); box-shadow: 0 10px 15px -3px rgba(0,0,0,0.1); }" +
            ".course-header { display: flex; justify-content: space-between; margin-bottom: 0.5rem; }" +
            ".course-title { margin: 0; font-size: 1.25rem; font-weight: 600; }" +
            ".price { font-weight: 700; font-size: 1.25rem; color: var(--text); }" +

            // Tables
            "table { width: 100%; border-collapse: collapse; background: white; border-radius: 12px; overflow: hidden; border: 1px solid var(--border); margin-top: 1rem; }"
            +
            "th, td { padding: 1rem; text-align: left; border-bottom: 1px solid var(--border); }" +
            "th { background: #f9fafb; font-weight: 600; font-size: 0.875rem; color: var(--text-light); }" +
            ".tabs { display: flex; gap: 1rem; margin-bottom: 1.5rem; border-bottom: 2px solid var(--border); }" +
            ".tab { padding: 0.75rem 1.5rem; cursor: pointer; font-weight: 600; color: var(--text-light); border-bottom: 2px solid transparent; margin-bottom: -2px; }"
            +
            ".tab.active { color: var(--primary); border-bottom-color: var(--primary); }" +

            "</style>";

    // --- Handlers ---

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                String html = "<html><head><title>Login</title>" + CSS + "</head><body>" +
                        "<div class='auth-wrapper'><div class='card'>" +
                        "<h1>Welcome Back</h1>" +
                        "<form method='POST' action='/'>" +
                        "<div class='form-group'><label>Email</label><input type='text' name='email'></div>" +
                        "<div class='form-group'><label>Password</label><input type='password' name='password'></div>" +
                        "<button type='submit' class='btn'>Log In</button>" +
                        "</form>" +
                        "<div style='text-align:center; margin-top:1.5rem; font-size:0.9rem;'>" +
                        "<a href='/register' style='color:var(--primary); text-decoration:none;'>Create Account</a> &bull; "
                        +
                        "<a href='/admin' style='color:var(--text-light); text-decoration:none;'>Admin Login</a>" +
                        "</div></div></div></body></html>";
                sendResponse(exchange, html);
            } else if ("POST".equalsIgnoreCase(method)) {
                Map<String, String> params = parseFormData(readRequestBody(exchange));
                Student student = studentDAO.login(params.get("email"), params.get("password"));
                if (student != null) {
                    redirect(exchange, "/dashboard?studentId=" + student.getStudentId());
                } else {
                    sendResponse(exchange, "<html><head>" + CSS
                            + "</head><body><div class='auth-wrapper'><div class='card'><h2>Error</h2><p>Invalid Credentials</p><a href='/' class='btn'>Try Again</a></div></div></body></html>");
                }
            }
        }
    }

    static class AdminLoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                String html = "<html><head><title>Admin Login</title>" + CSS + "</head><body>" +
                        "<div class='auth-wrapper'><div class='card'>" +
                        "<h1>Admin Portal</h1>" +
                        "<form method='POST' action='/admin'>" +
                        "<div class='form-group'><label>Email</label><input type='text' name='email' placeholder='admin@gmail.com'></div>"
                        +
                        "<div class='form-group'><label>Password</label><input type='password' name='password' placeholder='admin@1234'></div>"
                        +
                        "<button type='submit' class='btn' style='background:#1f2937;'>Enter Dashboard</button>" +
                        "</form>" +
                        "<div style='text-align:center; margin-top:1.5rem;'><a href='/' style='color:var(--text-light); text-decoration:none;'>&larr; Back to Student Login</a></div>"
                        +
                        "</div></div></body></html>";
                sendResponse(exchange, html);
            } else if ("POST".equalsIgnoreCase(method)) {
                String body = readRequestBody(exchange);
                System.out.println("Admin Login Attempt Body: " + body);
                Map<String, String> params = parseFormData(body);
                String email = params.get("email");
                String password = params.get("password");

                System.out.println("Checking Admin: " + email + " / " + password);

                Student user = studentDAO.login(email, password);

                if (user != null) {
                    System.out.println("User Found: " + user.getEmail() + " Role: " + user.getRole());
                    if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                        System.out.println("Redirecting to Dashboard...");
                        redirect(exchange, "/admin/dashboard");
                    } else {
                        System.out.println("User is NOT admin.");
                        sendResponse(exchange, "<html><head>" + CSS
                                + "</head><body><div class='auth-wrapper'><div class='card'><h2>Access Denied</h2><p>User found, but not an admin.</p><a href='/admin' class='btn'>Try Again</a></div></div></body></html>");
                    }
                } else {
                    System.out.println("User NOT found.");
                    sendResponse(exchange, "<html><head>" + CSS
                            + "</head><body><div class='auth-wrapper'><div class='card'><h2>Access Denied</h2><p>Invalid credentials.</p><a href='/admin' class='btn'>Try Again</a></div></div></body></html>");
                }
            }
        }
    }

    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                String html = "<html><head><title>Register</title>" + CSS + "</head><body>" +
                        "<div class='auth-wrapper'><div class='card'>" +
                        "<h1>Create Account</h1>" +
                        "<form method='POST' action='/register'>" +
                        "<div class='form-group'><label>Name</label><input type='text' name='name'></div>" +
                        "<div class='form-group'><label>Email</label><input type='text' name='email'></div>" +
                        "<div class='form-group'><label>Password</label><input type='password' name='password'></div>" +
                        "<button type='submit' class='btn'>Register</button>" +
                        "</form>" +
                        "<div style='text-align:center; margin-top:1.5rem;'><a href='/' style='color:var(--text-light); text-decoration:none;'>Already have an account? Log In</a></div>"
                        +
                        "</div></div></body></html>";
                sendResponse(exchange, html);
            } else if ("POST".equalsIgnoreCase(method)) {
                Map<String, String> params = parseFormData(readRequestBody(exchange));
                Student s = new Student(params.get("name"), params.get("email"), params.get("password"));
                if (studentDAO.registerStudent(s)) {
                    redirect(exchange, "/");
                } else {
                    sendResponse(exchange, "Registration failed.");
                }
            }
        }
    }

    static class StudentDashboardHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
            String sIdStr = params.get("studentId");
            if (sIdStr == null) {
                redirect(exchange, "/");
                return;
            }
            int studentId = Integer.parseInt(sIdStr);

            List<Course> courses = courseDAO.getAllCourses();
            List<Enrollment> myEnrollments = enrollmentDAO.getEnrollmentsByStudentId(studentId);

            StringBuilder html = new StringBuilder(
                    "<html><head><title>Student Dashboard</title>" + CSS + "</head><body>");
            html.append("<nav class='navbar'><div class='container nav-content'>")
                    .append("<a href='#' class='brand'>🎓 LearningHub</a>")
                    .append("<div class='nav-links'><span class='role-badge'>Student</span>")
                    .append("<a href='/' class='btn' style='width:auto; padding:0.5rem 1rem; background-color:#fee2e2; color:#dc2626;'>Logout</a></div>")
                    .append("</div></nav>");

            html.append("<div class='container' style='padding-top:2rem;'>");

            html.append("<div class='stats-grid'>")
                    .append("<div class='stat-card'><div class='stat-value'>").append(myEnrollments.size())
                    .append("</div><div class='stat-label'>My Enrollments</div></div>")
                    .append("<div class='stat-card'><div class='stat-value'>").append(courses.size())
                    .append("</div><div class='stat-label'>Available Courses</div></div>")
                    .append("</div>");

            html.append("<h2 style='margin-bottom:1.5rem;'>Available Courses</h2>");
            html.append("<div class='grid'>");
            for (Course c : courses) {
                boolean isEnrolled = myEnrollments.stream().anyMatch(e -> e.getCourseId() == c.getCourseId());
                html.append("<div class='course-card'>")
                        .append("<div class='course-header'><h3 class='course-title'>").append(c.getCourseName())
                        .append("</h3>")
                        .append("<span class='price'>$").append(c.getFee()).append("</span></div>")
                        .append("<p style='color:var(--text-light); margin:0.5rem 0 1.5rem;'>Duration: ")
                        .append(c.getDuration()).append("</p>");

                if (isEnrolled) {
                    html.append("<form action='/unenroll' method='POST' style='margin:0;'>")
                            .append("<input type='hidden' name='studentId' value='").append(studentId).append("'>")
                            .append("<input type='hidden' name='courseId' value='").append(c.getCourseId()).append("'>") // Logic
                                                                                                                         // needs
                                                                                                                         // EnrollId,
                                                                                                                         // but
                                                                                                                         // let's
                                                                                                                         // see
                                                                                                                         // if
                                                                                                                         // we
                                                                                                                         // can
                                                                                                                         // get
                                                                                                                         // it
                                                                                                                         // or
                                                                                                                         // just
                                                                                                                         // CourseId.
                                                                                                                         // EnrollDAO
                                                                                                                         // uses
                                                                                                                         // EnrollId.
                            // Actually, to use EnrollDAO.dropCourse(enrollId), we need to know the
                            // EnrollID.
                            // Retrieve it from myEnrollments list.
                            .append("<input type='hidden' name='enrollId' value='")
                            .append(myEnrollments.stream().filter(e -> e.getCourseId() == c.getCourseId()).findFirst()
                                    .get().getEnrollId())
                            .append("'>")
                            .append("<button class='btn' style='background:#fef2f2; color:#ef4444; border:1px solid #ef4444;'>Unenroll</button>")
                            .append("</form>");
                } else {
                    html.append("<form action='/enroll' method='POST' style='margin:0;'>")
                            .append("<input type='hidden' name='studentId' value='").append(studentId).append("'>")
                            .append("<input type='hidden' name='courseId' value='").append(c.getCourseId()).append("'>")
                            .append("<button type='submit' class='btn'>Enroll Now</button>")
                            .append("</form>");
                }
                html.append("</div>");
            }
            html.append("</div></div></body></html>");
            sendResponse(exchange, html.toString());
        }
    }

    static class AdminDashboardHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            List<Course> courses = courseDAO.getAllCourses();
            List<Student> students = studentDAO.getAllStudents();
            int totalEnrollments = enrollmentDAO.getAllEnrollments().size();

            StringBuilder html = new StringBuilder(
                    "<html><head><title>Admin Dashboard</title>" + CSS + "</head><body>");
            html.append("<nav class='navbar'><div class='container nav-content'>")
                    .append("<a href='#' class='brand'>🎓 LearningHub<span style='font-size:0.8rem; font-weight:400; color:var(--text-light); margin-left:0.5rem;'>Admin</span></a>")
                    .append("<div class='nav-links'><span class='role-badge role-admin'>Administrator</span>")
                    .append("<a href='/admin' class='btn' style='width:auto; padding:0.5rem 1rem; background-color:#fee2e2; color:#dc2626;'>Logout</a></div>")
                    .append("</div></nav>");

            html.append("<div class='container' style='padding-top:2rem;'>");

            // Stats
            html.append("<div class='stats-grid'>")
                    .append("<div class='stat-card'><div class='stat-value'>").append(students.size())
                    .append("</div><div class='stat-label'>Total Students</div></div>")
                    .append("<div class='stat-card'><div class='stat-value'>").append(courses.size())
                    .append("</div><div class='stat-label'>Active Courses</div></div>")
                    .append("<div class='stat-card'><a href='/admin/enrollments' style='text-decoration:none; color:inherit;'><div class='stat-value'>")
                    .append(totalEnrollments)
                    .append("</div><div class='stat-label'>Total Enrollments &rarr;</div></a></div>")
                    .append("</div>");

            html.append("<div style='display:flex; gap:2rem; align-items:start;'>");

            // Manage Courses Column
            html.append("<div style='flex:2;'>");
            html.append("<h2>Course Management</h2>");

            // Add Course Form
            html.append("<div class='card' style='max-width:100%; margin-bottom:2rem;'>")
                    .append("<h3 style='margin-top:0;'>Add New Course</h3>")
                    .append("<form action='/admin/add-course' method='POST' style='display:grid; grid-template-columns: 2fr 1fr 1fr auto; gap:1rem; align-items:end;'>")
                    .append("<div><label>Course Name</label><input type='text' name='name' required></div>")
                    .append("<div><label>Duration</label><input type='text' name='duration' required></div>")
                    .append("<div><label>Fee</label><input type='number' name='fee' required></div>")
                    .append("<button type='submit' class='btn' style='padding:0.75rem 1.5rem; height:46px;'>Add</button>")
                    .append("</form></div>");

            // Course List Table
            html.append(
                    "<table><thead><tr><th>ID</th><th>Course</th><th>Stats</th><th>Actions</th></tr></thead><tbody>");
            for (Course c : courses) {
                html.append("<tr>")
                        .append("<td>").append(c.getCourseId()).append("</td>")
                        .append("<td><strong>").append(c.getCourseName())
                        .append("</strong><br><span style='font-size:0.8rem; color:var(--text-light);'>")
                        .append(c.getDuration()).append(" • $").append(c.getFee()).append("</span></td>")
                        .append("<td>Active</td>")
                        .append("<td><div style='display:flex; gap:0.5rem;'>")
                        .append("<a href='/admin/update-course?courseId=").append(c.getCourseId())
                        .append("' class='btn btn-outline' style='width:auto; padding:0.5rem 0.75rem; text-decoration:none; font-size:0.8rem;'>Edit</a>")
                        .append("<form action='/admin/delete-course' method='POST' style='margin:0;' onsubmit='return confirm(\"Delete this course?\");'>")
                        .append("<input type='hidden' name='courseId' value='").append(c.getCourseId()).append("'>")
                        .append("<button class='btn btn-danger' style='width:auto; padding:0.5rem 1rem;'>Delete</button>")
                        .append("</form></div></td>")
                        .append("</tr>");
            }
            html.append("</tbody></table>");
            html.append("</div>");

            // Student List Column
            html.append("<div style='flex:1;'>");
            html.append("<h2>Recent Students</h2>");
            html.append("<table><thead><tr><th>ID</th><th>Name</th></tr></thead><tbody>");
            for (Student s : students) {
                html.append("<tr><td>").append(s.getStudentId()).append("</td><td>").append(s.getName())
                        .append("<div style='font-size:0.8rem; color:var(--text-light)'>").append(s.getEmail())
                        .append("</div></td></tr>");
            }
            html.append("</tbody></table>");
            html.append("</div>");

            html.append("</div></div></body></html>"); // End Grid & Container
            sendResponse(exchange, html.toString());
        }
    }

    static class AdminAddCourseHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> params = parseFormData(readRequestBody(exchange));
                Course c = new Course(params.get("name"), params.get("duration"), Integer.parseInt(params.get("fee")));
                courseDAO.addCourse(c);
                redirect(exchange, "/admin/dashboard");
            } else {
                redirect(exchange, "/admin/dashboard");
            }
        }
    }

    static class AdminDeleteCourseHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> params = parseFormData(readRequestBody(exchange));
                int id = Integer.parseInt(params.get("courseId"));
                courseDAO.deleteCourse(id);
                redirect(exchange, "/admin/dashboard");
            } else {
                redirect(exchange, "/admin/dashboard");
            }
        }
    }

    static class EnrollHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                try {
                    Map<String, String> params = parseFormData(readRequestBody(exchange));
                    int studentId = Integer.parseInt(params.get("studentId"));
                    int courseId = Integer.parseInt(params.get("courseId"));
                    enrollmentDAO.enrollStudent(studentId, courseId);
                    redirect(exchange, "/dashboard?studentId=" + studentId);
                } catch (Exception e) {
                    redirect(exchange, "/");
                }
            } else {
                redirect(exchange, "/");
            }
        }
    }

    static class UnenrollHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                try {
                    Map<String, String> params = parseFormData(readRequestBody(exchange));
                    int enrollId = Integer.parseInt(params.get("enrollId"));
                    int studentId = Integer.parseInt(params.get("studentId"));
                    enrollmentDAO.dropCourse(enrollId);
                    redirect(exchange, "/dashboard?studentId=" + studentId);
                } catch (Exception e) {
                    e.printStackTrace();
                    redirect(exchange, "/");
                }
            } else {
                redirect(exchange, "/");
            }
        }
    }

    static class AdminUpdateCourseHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                Map<String, String> params = parseQueryParams(exchange.getRequestURI().getQuery());
                int courseId = Integer.parseInt(params.get("courseId"));
                Course c = courseDAO.getCourseById(courseId);

                String html = "<html><head><title>Update Course</title>" + CSS + "</head><body>" +
                        "<div class='auth-wrapper'><div class='card'>" +
                        "<h1>Update Course</h1>" +
                        "<form method='POST' action='/admin/update-course'>" +
                        "<input type='hidden' name='courseId' value='" + c.getCourseId() + "'>" +
                        "<div class='form-group'><label>Course Name</label><input type='text' name='name' value='"
                        + c.getCourseName() + "' required></div>" +
                        "<div class='form-group'><label>Duration</label><input type='text' name='duration' value='"
                        + c.getDuration() + "' required></div>" +
                        "<div class='form-group'><label>Fee</label><input type='number' name='fee' value='" + c.getFee()
                        + "' required></div>" +
                        "<button type='submit' class='btn'>Update Course</button>" +
                        "</form>" +
                        "<div style='text-align:center; margin-top:1.5rem;'><a href='/admin/dashboard' style='color:var(--text-light); text-decoration:none;'>Cancel</a></div>"
                        +
                        "</div></div></body></html>";
                sendResponse(exchange, html);

            } else if ("POST".equalsIgnoreCase(method)) {
                Map<String, String> params = parseFormData(readRequestBody(exchange));
                Course c = new Course(
                        Integer.parseInt(params.get("courseId")),
                        params.get("name"),
                        params.get("duration"),
                        Integer.parseInt(params.get("fee")));
                courseDAO.updateCourse(c);
                redirect(exchange, "/admin/dashboard");
            }
        }
    }

    static class AdminEnrollmentsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            List<Enrollment> enrollments = enrollmentDAO.getAllEnrollments();

            StringBuilder html = new StringBuilder(
                    "<html><head><title>All Enrollments</title>" + CSS + "</head><body>");
            html.append("<nav class='navbar'><div class='container nav-content'>")
                    .append("<a href='/admin/dashboard' class='brand'>&larr; Back to Dashboard</a>")
                    .append("</div></nav>");

            html.append("<div class='container' style='padding-top:2rem;'>");
            html.append("<h2>All Student Enrollments</h2>");

            if (enrollments.isEmpty()) {
                html.append("<div class='empty-state'>No enrollments found.</div>");
            } else {
                html.append(
                        "<table><thead><tr><th>Enroll ID</th><th>Student Name</th><th>Course Name</th><th>Date</th><th>Action</th></tr></thead><tbody>");
                for (Enrollment e : enrollments) {
                    html.append("<tr>")
                            .append("<td>").append(e.getEnrollId()).append("</td>")
                            .append("<td>").append(e.getStudentName()).append("</td>")
                            .append("<td>").append(e.getCourseName()).append("</td>")
                            .append("<td>").append(e.getEnrollmentDate()).append("</td>")
                            .append("<td>")
                            // Optional: Admin Drop
                            .append("<form action='/unenroll' method='POST' style='margin:0;' onsubmit='return confirm(\"Remove this enrollment?\");'>")
                            .append("<input type='hidden' name='enrollId' value='").append(e.getEnrollId()).append("'>")
                            .append("<input type='hidden' name='studentId' value='").append(e.getStudentId())
                            .append("'>") // Redirect needs this, but admin doesn't need to go to student dash.
                            // Actually UnenrollHandler redirects to student dashboard. We might need a
                            // separate AdminUnenrollHandler or logic.
                            // For now, let's keep it simple or not add button to avoid bad redirect.
                            // Let's just show data.
                            .append("</form>")
                            .append("View Only")
                            .append("</td>")
                            .append("</tr>");
                }
                html.append("</tbody></table>");
            }
            html.append("</div></body></html>");
            sendResponse(exchange, html.toString());
        }
    }

    // --- Helpers ---
    private static void sendResponse(HttpExchange exchange, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8"); // Content Type Fixed
        exchange.sendResponseHeaders(200, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
    }

    private static String readRequestBody(HttpExchange exchange) throws IOException {
        java.util.Scanner s = new java.util.Scanner(exchange.getRequestBody()).useDelimiter("\\A");
        return s.hasNext() ? s.next() : "";
    }

    private static Map<String, String> parseFormData(String formData) throws UnsupportedEncodingException {
        Map<String, String> map = new HashMap<>();
        String[] pairs = formData.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2) {
                String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8.name());
                String value = URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8.name());
                map.put(key, value);
            }
        }
        return map;
    }

    private static Map<String, String> parseQueryParams(String query) throws UnsupportedEncodingException {
        if (query == null)
            return new HashMap<>();
        return parseFormData(query);
    }
}
