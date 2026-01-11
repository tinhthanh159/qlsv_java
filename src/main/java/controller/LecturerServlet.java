package controller;

import dao.FacultyDAO;
import dao.LecturerDAO;
import model.Faculty;
import model.Lecturer;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet(name = "LecturerServlet", urlPatterns = { "/lecturers", "/lecturers/add", "/lecturers/edit",
        "/lecturers/delete", "/lecturers/save", "/lecturers/update" })
public class LecturerServlet extends HttpServlet {
    private LecturerDAO lecturerDAO = new LecturerDAO();
    private FacultyDAO facultyDAO = new FacultyDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/lecturers/add":
                showAddForm(request, response);
                break;
            case "/lecturers/edit":
                showEditForm(request, response);
                break;
            case "/lecturers/delete":
                deleteLecturer(request, response);
                break;
            default:
                listLecturers(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        if (action.equals("/lecturers/save")) {
            saveLecturer(request, response);
        } else if (action.equals("/lecturers/update")) {
            updateLecturer(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listLecturers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Lecturer> list = lecturerDAO.getAllLecturers();
        request.setAttribute("lecturers", list);
        request.getRequestDispatcher("/lecturers/index.jsp").forward(request, response);
    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Faculty> faculties = facultyDAO.getAllFaculties();
        request.setAttribute("faculties", faculties);
        request.getRequestDispatcher("/lecturers/form.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            Lecturer existingLecturer = lecturerDAO.getLecturerById(id);
            List<Faculty> faculties = facultyDAO.getAllFaculties();

            request.setAttribute("lecturer", existingLecturer);
            request.setAttribute("faculties", faculties);
            request.getRequestDispatcher("/lecturers/form.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/lecturers");
        }
    }

    private void saveLecturer(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Lecturer l = new Lecturer();
            l.setLecturerCode(request.getParameter("lecturer_code"));
            l.setFullName(request.getParameter("full_name"));
            l.setGender(request.getParameter("gender"));
            l.setPhone(request.getParameter("phone"));
            l.setEmail(request.getParameter("email"));
            l.setAcademicTitle(request.getParameter("academic_title"));
            l.setDegree(request.getParameter("degree"));
            l.setFacultyId(Long.parseLong(request.getParameter("faculty_id")));

            String dobStr = request.getParameter("dob");
            if (dobStr != null && !dobStr.isEmpty()) {
                l.setDob(LocalDate.parse(dobStr));
            }

            l.setStatus("working"); // Default

            lecturerDAO.addLecturer(l);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/lecturers");
    }

    private void updateLecturer(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Lecturer l = new Lecturer();
            l.setId(Long.parseLong(request.getParameter("id")));
            l.setLecturerCode(request.getParameter("lecturer_code"));
            l.setFullName(request.getParameter("full_name"));
            l.setGender(request.getParameter("gender"));
            l.setPhone(request.getParameter("phone"));
            l.setEmail(request.getParameter("email"));
            l.setAcademicTitle(request.getParameter("academic_title"));
            l.setDegree(request.getParameter("degree"));
            l.setFacultyId(Long.parseLong(request.getParameter("faculty_id")));

            String dobStr = request.getParameter("dob");
            if (dobStr != null && !dobStr.isEmpty()) {
                l.setDob(LocalDate.parse(dobStr));
            }

            l.setStatus(request.getParameter("status"));

            lecturerDAO.updateLecturer(l);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/lecturers");
    }

    private void deleteLecturer(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            lecturerDAO.deleteLecturer(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/lecturers");
    }
}
