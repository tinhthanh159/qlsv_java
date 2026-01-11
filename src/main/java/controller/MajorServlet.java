package controller;

import dao.MajorDAO;
import dao.FacultyDAO;
import model.Major;
import model.Faculty;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "MajorServlet", urlPatterns = { "/majors", "/majors/add", "/majors/edit", "/majors/delete",
        "/majors/save", "/majors/update" })
public class MajorServlet extends HttpServlet {
    private MajorDAO majorDAO = new MajorDAO();
    private FacultyDAO facultyDAO = new FacultyDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/majors/add":
                showAddForm(request, response);
                break;
            case "/majors/edit":
                showEditForm(request, response);
                break;
            case "/majors/delete":
                deleteMajor(request, response);
                break;
            default:
                listMajors(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        if (action.equals("/majors/save")) {
            saveMajor(request, response);
        } else if (action.equals("/majors/update")) {
            updateMajor(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listMajors(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Major> list = majorDAO.getAllMajors();
        request.setAttribute("majors", list);
        request.getRequestDispatcher("/majors/index.jsp").forward(request, response);
    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Faculty> faculties = facultyDAO.getAllFaculties();
        request.setAttribute("faculties", faculties);
        request.getRequestDispatcher("/majors/form.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            Major existingMajor = majorDAO.getMajorById(id);
            List<Faculty> faculties = facultyDAO.getAllFaculties();

            request.setAttribute("major", existingMajor);
            request.setAttribute("faculties", faculties);
            request.getRequestDispatcher("/majors/form.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/majors");
        }
    }

    private void saveMajor(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long facultyId = Long.parseLong(request.getParameter("faculty_id"));
        String code = request.getParameter("code");
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String status = request.getParameter("status");

        Major m = new Major();
        m.setFacultyId(facultyId);
        m.setCode(code);
        m.setName(name);
        m.setDescription(description);
        m.setStatus(status != null ? status : "active");

        majorDAO.addMajor(m);
        response.sendRedirect(request.getContextPath() + "/majors");
    }

    private void updateMajor(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            long facultyId = Long.parseLong(request.getParameter("faculty_id"));
            String code = request.getParameter("code");
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            String status = request.getParameter("status");

            Major m = new Major();
            m.setId(id);
            m.setFacultyId(facultyId);
            m.setCode(code);
            m.setName(name);
            m.setDescription(description);
            m.setStatus(status);

            majorDAO.updateMajor(m);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/majors");
    }

    private void deleteMajor(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            majorDAO.deleteMajor(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/majors");
    }
}
