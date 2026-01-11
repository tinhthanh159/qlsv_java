package controller;

import dao.FacultyDAO;
import model.Faculty;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "FacultyServlet", urlPatterns = { "/faculties", "/faculties/add", "/faculties/edit",
        "/faculties/delete", "/faculties/save", "/faculties/update" })
public class FacultyServlet extends HttpServlet {
    private FacultyDAO facultyDAO = new FacultyDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/faculties/add":
                showAddForm(request, response);
                break;
            case "/faculties/edit":
                showEditForm(request, response);
                break;
            case "/faculties/delete":
                deleteFaculty(request, response);
                break;
            default:
                listFaculties(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        if (action.equals("/faculties/save")) {
            saveFaculty(request, response);
        } else if (action.equals("/faculties/update")) {
            updateFaculty(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listFaculties(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Faculty> list = facultyDAO.getAllFaculties();
        request.setAttribute("faculties", list);
        request.getRequestDispatcher("/faculties/index.jsp").forward(request, response);
    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/faculties/form.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            Faculty existingFaculty = facultyDAO.getFacultyById(id);
            request.setAttribute("faculty", existingFaculty);
            request.getRequestDispatcher("/faculties/form.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/faculties");
        }
    }

    private void saveFaculty(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String code = request.getParameter("code");
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String status = request.getParameter("status"); // active by default?

        Faculty f = new Faculty();
        f.setCode(code);
        f.setName(name);
        f.setDescription(description);
        f.setStatus(status != null ? status : "active");

        facultyDAO.addFaculty(f);
        response.sendRedirect(request.getContextPath() + "/faculties");
    }

    private void updateFaculty(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            String code = request.getParameter("code");
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            String status = request.getParameter("status");

            Faculty f = new Faculty();
            f.setId(id);
            f.setCode(code);
            f.setName(name);
            f.setDescription(description);
            f.setStatus(status);

            facultyDAO.updateFaculty(f);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/faculties");
    }

    private void deleteFaculty(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            facultyDAO.deleteFaculty(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/faculties");
    }
}
