package controller;

import dao.ClassDAO;
import dao.MajorDAO;
import dao.StudentDAO;
import model.Clazz;
import model.Major;
import model.Student;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

import java.util.List;

@WebServlet(name = "StudentServlet", urlPatterns = { "/students", "/students/add", "/students/edit", "/students/delete",
        "/students/save", "/students/update" })
public class StudentServlet extends HttpServlet {
    private StudentDAO studentDAO = new StudentDAO();
    private ClassDAO classDAO = new ClassDAO();
    private MajorDAO majorDAO = new MajorDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/students/add":
                showAddForm(request, response);
                break;
            case "/students/edit":
                showEditForm(request, response);
                break;
            case "/students/delete":
                deleteStudent(request, response);
                break;
            default:
                listStudents(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        if (action.equals("/students/save")) {
            saveStudent(request, response);
        } else if (action.equals("/students/update")) {
            updateStudent(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listStudents(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Student> list = studentDAO.getAllStudents();
        request.setAttribute("students", list);
        request.getRequestDispatcher("/students/index.jsp").forward(request, response);
    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Clazz> classes = classDAO.getAllClasses();
        request.setAttribute("classes", classes);
        request.getRequestDispatcher("/students/form.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            Student existingStudent = studentDAO.getStudentById(id);
            List<Clazz> classes = classDAO.getAllClasses();

            request.setAttribute("student", existingStudent);
            request.setAttribute("classes", classes);
            request.getRequestDispatcher("/students/form.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/students");
        }
    }

    private void saveStudent(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long classId = Long.parseLong(request.getParameter("class_id"));

            // Auto-derive Major and Faculty
            Clazz c = classDAO.getClassById(classId);
            long majorId = c.getMajorId();
            Major m = majorDAO.getMajorById(majorId);
            long facultyId = m.getFacultyId();

            Student s = new Student();
            s.setStudentCode(request.getParameter("student_code"));
            s.setFullName(request.getParameter("full_name"));
            s.setGender(request.getParameter("gender"));
            s.setPhone(request.getParameter("phone"));
            s.setEmail(request.getParameter("email"));
            s.setAddress(request.getParameter("address"));

            String dobStr = request.getParameter("dob");
            if (dobStr != null && !dobStr.isEmpty()) {
                s.setDob(LocalDate.parse(dobStr));
            }

            s.setClassId(classId);
            s.setMajorId(majorId);
            s.setFacultyId(facultyId);
            s.setStatus("studying"); // Default

            studentDAO.addStudent(s);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/students");
    }

    private void updateStudent(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            long classId = Long.parseLong(request.getParameter("class_id"));

            // Re-derive in case class changed
            Clazz c = classDAO.getClassById(classId);
            long majorId = c.getMajorId();
            Major m = majorDAO.getMajorById(majorId);
            long facultyId = m.getFacultyId();

            Student s = new Student();
            s.setId(id);
            s.setStudentCode(request.getParameter("student_code"));
            s.setFullName(request.getParameter("full_name"));
            s.setGender(request.getParameter("gender"));
            s.setPhone(request.getParameter("phone"));
            s.setEmail(request.getParameter("email"));
            s.setAddress(request.getParameter("address"));

            String dobStr = request.getParameter("dob");
            if (dobStr != null && !dobStr.isEmpty()) {
                s.setDob(LocalDate.parse(dobStr));
            }

            s.setClassId(classId);
            s.setMajorId(majorId);
            s.setFacultyId(facultyId);
            s.setStatus(request.getParameter("status"));

            studentDAO.updateStudent(s);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/students");
    }

    private void deleteStudent(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            studentDAO.deleteStudent(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/students");
    }
}
