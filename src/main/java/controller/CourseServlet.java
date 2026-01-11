package controller;

import dao.CourseDAO;
import dao.MajorDAO;
import model.Course;
import model.Major;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "CourseServlet", urlPatterns = { "/courses", "/courses/add", "/courses/edit", "/courses/delete",
        "/courses/save", "/courses/update" })
public class CourseServlet extends HttpServlet {
    private CourseDAO courseDAO = new CourseDAO();
    private MajorDAO majorDAO = new MajorDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/courses/add":
                showAddForm(request, response);
                break;
            case "/courses/edit":
                showEditForm(request, response);
                break;
            case "/courses/delete":
                deleteCourse(request, response);
                break;
            default:
                listCourses(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        if (action.equals("/courses/save")) {
            saveCourse(request, response);
        } else if (action.equals("/courses/update")) {
            updateCourse(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listCourses(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Course> list = courseDAO.getAllCourses();
        request.setAttribute("courses", list);
        request.getRequestDispatcher("/courses/index.jsp").forward(request, response);
    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Major> majors = majorDAO.getAllMajors();
        request.setAttribute("majors", majors);
        request.getRequestDispatcher("/courses/form.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            Course existingCourse = courseDAO.getCourseById(id);
            List<Major> majors = majorDAO.getAllMajors();

            request.setAttribute("course", existingCourse);
            request.setAttribute("majors", majors);
            request.getRequestDispatcher("/courses/form.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/courses");
        }
    }

    private void saveCourse(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Course c = new Course();
            c.setMajorId(Long.parseLong(request.getParameter("major_id")));
            c.setCode(request.getParameter("code"));
            c.setName(request.getParameter("name"));
            c.setNumberOfCredits(Integer.parseInt(request.getParameter("number_of_credits")));
            c.setTheoryHours(Integer.parseInt(request.getParameter("theory_hours")));
            c.setPracticeHours(Integer.parseInt(request.getParameter("practice_hours")));
            c.setDescription(request.getParameter("description"));
            c.setStatus(request.getParameter("status") != null ? request.getParameter("status") : "active");

            courseDAO.addCourse(c);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/courses");
    }

    private void updateCourse(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Course c = new Course();
            c.setId(Long.parseLong(request.getParameter("id")));
            c.setMajorId(Long.parseLong(request.getParameter("major_id")));
            c.setCode(request.getParameter("code"));
            c.setName(request.getParameter("name"));
            c.setNumberOfCredits(Integer.parseInt(request.getParameter("number_of_credits")));
            c.setTheoryHours(Integer.parseInt(request.getParameter("theory_hours")));
            c.setPracticeHours(Integer.parseInt(request.getParameter("practice_hours")));
            c.setDescription(request.getParameter("description"));
            c.setStatus(request.getParameter("status"));

            courseDAO.updateCourse(c);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/courses");
    }

    private void deleteCourse(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            courseDAO.deleteCourse(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/courses");
    }
}
