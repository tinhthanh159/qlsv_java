package controller;

import dao.ClassDAO;
import dao.MajorDAO;
import model.Clazz;
import model.Major;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "ClassServlet", urlPatterns = { "/classes", "/classes/add", "/classes/edit", "/classes/delete",
        "/classes/save", "/classes/update" })
public class ClassServlet extends HttpServlet {
    private ClassDAO classDAO = new ClassDAO();
    private MajorDAO majorDAO = new MajorDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/classes/add":
                showAddForm(request, response);
                break;
            case "/classes/edit":
                showEditForm(request, response);
                break;
            case "/classes/delete":
                deleteClass(request, response);
                break;
            default:
                listClasses(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        if (action.equals("/classes/save")) {
            saveClass(request, response);
        } else if (action.equals("/classes/update")) {
            updateClass(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listClasses(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Clazz> list = classDAO.getAllClasses();
        request.setAttribute("classes", list);
        request.getRequestDispatcher("/classes/index.jsp").forward(request, response);
    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Major> majors = majorDAO.getAllMajors();
        request.setAttribute("majors", majors);
        request.getRequestDispatcher("/classes/form.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            Clazz existingClass = classDAO.getClassById(id);
            List<Major> majors = majorDAO.getAllMajors();

            request.setAttribute("clazz", existingClass);
            request.setAttribute("majors", majors);
            request.getRequestDispatcher("/classes/form.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/classes");
        }
    }

    private void saveClass(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long majorId = Long.parseLong(request.getParameter("major_id"));
        String code = request.getParameter("code");
        String name = request.getParameter("name");
        String courseYear = request.getParameter("course_year");
        String description = request.getParameter("description");
        String status = request.getParameter("status");

        Clazz c = new Clazz();
        c.setMajorId(majorId);
        c.setCode(code);
        c.setName(name);
        c.setCourseYear(courseYear);
        c.setDescription(description);
        c.setStatus(status != null ? status : "active");

        classDAO.addClass(c);
        response.sendRedirect(request.getContextPath() + "/classes");
    }

    private void updateClass(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            long majorId = Long.parseLong(request.getParameter("major_id"));
            String code = request.getParameter("code");
            String name = request.getParameter("name");
            String courseYear = request.getParameter("course_year");
            String description = request.getParameter("description");
            String status = request.getParameter("status");

            Clazz c = new Clazz();
            c.setId(id);
            c.setMajorId(majorId);
            c.setCode(code);
            c.setName(name);
            c.setCourseYear(courseYear);
            c.setDescription(description);
            c.setStatus(status);

            classDAO.updateClass(c);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/classes");
    }

    private void deleteClass(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            classDAO.deleteClass(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/classes");
    }
}
