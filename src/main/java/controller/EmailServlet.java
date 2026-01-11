package controller;

import dao.GradeDAO;
import dao.StudentDAO;
import dao.CourseClassDAO;
import model.Grade;
import model.Student;
import model.CourseClass;
import service.EmailService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "EmailServlet", urlPatterns = { "/api/send-email" })
public class EmailServlet extends HttpServlet {

    private EmailService emailService = new EmailService();
    private StudentDAO studentDAO = new StudentDAO();
    private CourseClassDAO courseClassDAO = new CourseClassDAO();
    private GradeDAO gradeDAO = new GradeDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String studentIdRaw = request.getParameter("student_id");
        String classIdRaw = request.getParameter("class_id");

        if (studentIdRaw == null || classIdRaw == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Missing parameters");
            return;
        }

        try {
            long studentId = Long.parseLong(studentIdRaw);
            long classId = Long.parseLong(classIdRaw);

            Student student = studentDAO.getStudentById(studentId);
            CourseClass courseClass = courseClassDAO.getCourseClassById(classId);

            // Get grades to confirm GPA (optional but good for validation)
            List<Grade> grades = gradeDAO.getGradesByClassId(classId);
            Grade studentGrade = null;
            for (Grade g : grades) {
                if (g.getStudentId() == studentId) {
                    studentGrade = g;
                    break;
                }
            }

            if (student == null || courseClass == null || studentGrade == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("Student or Class not found");
                return;
            }

            if (student.getEmail() == null || student.getEmail().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_PRECONDITION_FAILED);
                response.getWriter().write("Student has no email address");
                return;
            }

            // Send Email
            emailService.sendWarningEmail(student.getEmail(), student.getFullName(), courseClass.getCourseName(),
                    studentGrade.getGpa());

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("Email sent successfully to " + student.getEmail());

        } catch (Throwable e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Error sending email: " + e.getMessage());
        }
    }
}
