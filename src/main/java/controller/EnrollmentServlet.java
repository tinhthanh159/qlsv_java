package controller;

import dao.CourseClassDAO;
import dao.EnrollmentDAO;
import dao.StudentDAO;
import model.CourseClass;
import model.CourseClassStudent;
import model.Student;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "EnrollmentServlet", urlPatterns = { "/enrollments", "/enrollments/add", "/enrollments/delete" })
public class EnrollmentServlet extends HttpServlet {
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private CourseClassDAO courseClassDAO = new CourseClassDAO();
    private StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/enrollments/delete":
                deleteEnrollment(request, response);
                break;
            default:
                listEnrollments(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        if (action.equals("/enrollments/add")) {
            addEnrollment(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listEnrollments(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String classIdStr = request.getParameter("class_id");
        List<CourseClass> courseClasses = courseClassDAO.getAllCourseClasses();
        request.setAttribute("courseClasses", courseClasses);

        if (classIdStr != null && !classIdStr.isEmpty()) {
            long classId = Long.parseLong(classIdStr);
            List<CourseClassStudent> enrollments = enrollmentDAO.getStudentsByClassId(classId);
            List<Student> allStudents = studentDAO.getAllStudents(); // Should filter out already enrolled ones in real
                                                                     // app

            CourseClass selectedClass = courseClassDAO.getCourseClassById(classId);

            request.setAttribute("selectedClass", selectedClass);
            request.setAttribute("enrollments", enrollments);
            request.setAttribute("allStudents", allStudents);
        }

        request.getRequestDispatcher("/enrollments/index.jsp").forward(request, response);
    }

    private void addEnrollment(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long classId = Long.parseLong(request.getParameter("class_id"));
            long studentId = Long.parseLong(request.getParameter("student_id"));

            enrollmentDAO.enrollStudent(classId, studentId);

            response.sendRedirect(request.getContextPath() + "/enrollments?class_id=" + classId);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/enrollments");
        }
    }

    private void deleteEnrollment(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String classIdParam = request.getParameter("class_id");
        try {
            long id = Long.parseLong(request.getParameter("id"));
            enrollmentDAO.removeStudent(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/enrollments?class_id=" + classIdParam);
    }
}
