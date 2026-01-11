package controller;

import dao.AttendanceDAO;
import dao.CourseClassDAO;
import dao.EnrollmentDAO;
import model.Attendance;
import model.AttendanceSession;
import model.CourseClass;
import model.CourseClassStudent;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@WebServlet(name = "AttendanceServlet", urlPatterns = { "/attendance", "/attendance/create-session",
        "/attendance/save-session", "/attendance/check", "/attendance/save-check", "/attendance/student-check",
        "/attendance/api/get-check" })
public class AttendanceServlet extends HttpServlet {
    private AttendanceDAO attendanceDAO = new AttendanceDAO();
    private CourseClassDAO courseClassDAO = new CourseClassDAO();
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/attendance/create-session":
                showCreateSessionForm(request, response);
                break;
            case "/attendance/check":
                showCheckAttendanceForm(request, response);
                break;
            case "/attendance/student-check":
                handleStudentSelfCheck(request, response);
                break;
            case "/attendance/api/get-check":
                handleGetCheckAPI(request, response);
                break;
            default:
                listSessions(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        if (action.equals("/attendance/save-session")) {
            saveSession(request, response);
        } else if (action.equals("/attendance/save-check")) {
            saveCheck(request, response);
        } else if (action.equals("/attendance/student-check")) {
            // Optional: Handle POST if we want a confirmation button
            handleStudentSelfCheck(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listSessions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String classIdStr = request.getParameter("class_id");
        List<CourseClass> courseClasses = courseClassDAO.getAllCourseClasses();
        request.setAttribute("courseClasses", courseClasses);

        if (classIdStr != null && !classIdStr.isEmpty()) {
            long classId = Long.parseLong(classIdStr);
            List<AttendanceSession> sessions = attendanceDAO.getSessionsByClass(classId);
            CourseClass selectedClass = courseClassDAO.getCourseClassById(classId);

            request.setAttribute("selectedClass", selectedClass);
            request.setAttribute("sessions", sessions);
        }

        request.getRequestDispatcher("/attendance/index.jsp").forward(request, response);
    }

    private void showCreateSessionForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String classIdStr = request.getParameter("class_id");
        if (classIdStr != null) {
            long classId = Long.parseLong(classIdStr);
            CourseClass selectedClass = courseClassDAO.getCourseClassById(classId);
            request.setAttribute("selectedClass", selectedClass);
            request.getRequestDispatcher("/attendance/form.jsp").forward(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/attendance");
        }
    }

    private void saveSession(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long classId = Long.parseLong(request.getParameter("class_id"));
        try {
            AttendanceSession as = new AttendanceSession();
            as.setCourseClassId(classId);
            as.setSessionDate(LocalDate.parse(request.getParameter("session_date")));
            as.setStartTime(LocalTime.parse(request.getParameter("start_time")));
            as.setEndTime(LocalTime.parse(request.getParameter("end_time")));
            as.setQrCodeToken(UUID.randomUUID().toString()); // Simple token gen
            as.setStatus("open");

            attendanceDAO.addSession(as);

            response.sendRedirect(request.getContextPath() + "/attendance?class_id=" + classId);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/attendance/create-session?class_id=" + classId);
        }
    }

    private void showCheckAttendanceForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long sessionId = Long.parseLong(request.getParameter("session_id"));
        AttendanceSession session = attendanceDAO.getSessionById(sessionId);

        // Auto-Close Logic
        if ("open".equals(session.getStatus())) {
            java.time.LocalDateTime sessionEndDateTime = java.time.LocalDateTime.of(session.getSessionDate(),
                    session.getEndTime());
            if (java.time.LocalDateTime.now().isAfter(sessionEndDateTime)) {
                session.setStatus("closed");
                attendanceDAO.updateSessionStatus(sessionId, "closed");
            }
        }

        CourseClass courseClass = courseClassDAO.getCourseClassById(session.getCourseClassId());

        // Get all enrolled students
        List<CourseClassStudent> enrolledStudents = enrollmentDAO.getStudentsByClassId(courseClass.getId());

        // Get existing attendance records
        List<Attendance> existingAttendances = attendanceDAO.getAttendancesBySession(sessionId);
        Map<Long, String> statusMap = new HashMap<>(); // studentId -> status

        for (Attendance a : existingAttendances) {
            statusMap.put(a.getStudentId(), a.getStatus());
        }

        request.setAttribute("session", session);
        request.setAttribute("courseClass", courseClass);
        request.setAttribute("students", enrolledStudents);
        request.setAttribute("statusMap", statusMap);

        request.getRequestDispatcher("/attendance/check.jsp").forward(request, response);
    }

    private void saveCheck(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long sessionId = Long.parseLong(request.getParameter("session_id"));
        long classId = Long.parseLong(request.getParameter("class_id"));

        // Enrolled students to iterate over
        List<CourseClassStudent> enrolledStudents = enrollmentDAO.getStudentsByClassId(classId);

        for (CourseClassStudent s : enrolledStudents) {
            String statusParam = request.getParameter("status_" + s.getStudentId());
            if (statusParam != null) {
                Attendance a = new Attendance();
                a.setAttendanceSessionId(sessionId);
                a.setCourseClassId(classId);
                a.setStudentId(s.getStudentId());
                a.setStatus(statusParam);
                attendanceDAO.saveAttendance(a);
            }
        }

        response.sendRedirect(request.getContextPath() + "/attendance?class_id=" + classId);
    }

    // API for Real-time Updates (JSON)
    private void handleGetCheckAPI(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long sessionId = Long.parseLong(request.getParameter("session_id"));
        List<Attendance> existingAttendances = attendanceDAO.getAttendancesBySession(sessionId);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        StringBuilder json = new StringBuilder("{");
        json.append("\"attendances\": [");
        for (int i = 0; i < existingAttendances.size(); i++) {
            Attendance a = existingAttendances.get(i);
            json.append(String.format("{\"studentId\": %d, \"status\": \"%s\"}", a.getStudentId(), a.getStatus()));
            if (i < existingAttendances.size() - 1)
                json.append(",");
        }
        json.append("],");

        // Also return session status
        AttendanceSession session = attendanceDAO.getSessionById(sessionId);
        json.append(String.format("\"sessionStatus\": \"%s\"", session.getStatus()));
        json.append("}");

        response.getWriter().write(json.toString());
    }

    private void handleStudentSelfCheck(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        model.User user = (model.User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (!"student".equalsIgnoreCase(user.getRole())) {
            request.setAttribute("error", "Chỉ sinh viên mới có thể tự điểm danh.");
            request.getRequestDispatcher("/attendance/student_result.jsp").forward(request, response);
            return;
        }

        try {
            long sessionId = Long.parseLong(request.getParameter("session_id"));

            // Verify Student exists
            dao.StudentDAO studentDAO = new dao.StudentDAO();
            model.Student student = studentDAO.getStudentByUserId(user.getId());
            if (student == null) {
                request.setAttribute("error", "Không tìm thấy thông tin sinh viên.");
                request.getRequestDispatcher("/attendance/student_result.jsp").forward(request, response);
                return;
            }

            // Verify Session
            AttendanceSession session = attendanceDAO.getSessionById(sessionId);
            if (session == null) {
                request.setAttribute("error", "Buổi điểm danh không tồn tại.");
                request.getRequestDispatcher("/attendance/student_result.jsp").forward(request, response);
                return;
            }

            if (!"open".equals(session.getStatus())) {
                request.setAttribute("error", "Buổi điểm danh đã đóng.");
                request.getRequestDispatcher("/attendance/student_result.jsp").forward(request, response);
                return;
            }

            // Verify Enrollment
            CourseClass courseClass = courseClassDAO.getCourseClassById(session.getCourseClassId());
            List<CourseClassStudent> enrolled = enrollmentDAO.getStudentsByClassId(courseClass.getId());
            boolean found = false;
            for (CourseClassStudent s : enrolled) {
                if (s.getStudentId() == student.getId()) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                request.setAttribute("error", "Bạn không tham gia lớp học phần này.");
                request.getRequestDispatcher("/attendance/student_result.jsp").forward(request, response);
                return;
            }

            // Save Attendance (Present)
            Attendance a = new Attendance();
            a.setAttendanceSessionId(sessionId);
            a.setCourseClassId(courseClass.getId());
            a.setStudentId(student.getId());
            a.setStatus("present");
            attendanceDAO.saveAttendance(a);

            request.setAttribute("success", "Điểm danh thành công! (" + LocalDate.now() + " " + LocalTime.now() + ")");
            request.setAttribute("courseClass", courseClass);
            request.getRequestDispatcher("/attendance/student_result.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Session ID");
        }
    }
}
