package controller;

import dao.CourseClassDAO;
import dao.CourseDAO;
import dao.LecturerDAO;
import model.CourseClass;
import model.Course;
import model.Lecturer;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet(name = "CourseClassServlet", urlPatterns = { "/course-classes", "/course-classes/add",
        "/course-classes/edit", "/course-classes/delete", "/course-classes/save", "/course-classes/update" })
public class CourseClassServlet extends HttpServlet {
    private CourseClassDAO courseClassDAO = new CourseClassDAO();
    private CourseDAO courseDAO = new CourseDAO();
    private LecturerDAO lecturerDAO = new LecturerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/course-classes/add":
                showAddForm(request, response);
                break;
            case "/course-classes/edit":
                showEditForm(request, response);
                break;
            case "/course-classes/delete":
                deleteCourseClass(request, response);
                break;
            default:
                listCourseClasses(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        if (action.equals("/course-classes/save")) {
            saveCourseClass(request, response);
        } else if (action.equals("/course-classes/update")) {
            updateCourseClass(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listCourseClasses(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<CourseClass> list = courseClassDAO.getAllCourseClasses();
        request.setAttribute("courseClasses", list);
        request.getRequestDispatcher("/course-classes/index.jsp").forward(request, response);
    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Course> courses = courseDAO.getAllCourses();
        List<Lecturer> lecturers = lecturerDAO.getAllLecturers();

        request.setAttribute("courses", courses);
        request.setAttribute("lecturers", lecturers);
        request.getRequestDispatcher("/course-classes/form.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            CourseClass existing = courseClassDAO.getCourseClassById(id);
            List<Course> courses = courseDAO.getAllCourses();
            List<Lecturer> lecturers = lecturerDAO.getAllLecturers();

            request.setAttribute("courseClass", existing);
            request.setAttribute("courses", courses);
            request.setAttribute("lecturers", lecturers);
            request.getRequestDispatcher("/course-classes/form.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/course-classes");
        }
    }

    private void saveCourseClass(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            CourseClass cc = new CourseClass();
            cc.setCourseId(Long.parseLong(request.getParameter("course_id")));
            cc.setLecturerId(Long.parseLong(request.getParameter("lecturer_id")));
            cc.setClassroom(request.getParameter("classroom"));
            cc.setSemester(request.getParameter("semester"));
            cc.setSchoolYear(request.getParameter("school_year"));
            cc.setDayOfWeek(request.getParameter("day_of_week"));
            cc.setPeriodFrom(request.getParameter("period_from"));
            cc.setPeriodTo(request.getParameter("period_to"));

            String startDate = request.getParameter("start_date");
            if (startDate != null && !startDate.isEmpty())
                cc.setStartDate(LocalDate.parse(startDate));

            String endDate = request.getParameter("end_date");
            if (endDate != null && !endDate.isEmpty())
                cc.setEndDate(LocalDate.parse(endDate));

            cc.setStatus(request.getParameter("status") != null ? request.getParameter("status") : "active");

            courseClassDAO.addCourseClass(cc);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/course-classes");
    }

    private void updateCourseClass(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            CourseClass cc = new CourseClass();
            cc.setId(Long.parseLong(request.getParameter("id")));
            cc.setCourseId(Long.parseLong(request.getParameter("course_id")));
            cc.setLecturerId(Long.parseLong(request.getParameter("lecturer_id")));
            cc.setClassroom(request.getParameter("classroom"));
            cc.setSemester(request.getParameter("semester"));
            cc.setSchoolYear(request.getParameter("school_year"));
            cc.setDayOfWeek(request.getParameter("day_of_week"));
            cc.setPeriodFrom(request.getParameter("period_from"));
            cc.setPeriodTo(request.getParameter("period_to"));

            String startDate = request.getParameter("start_date");
            if (startDate != null && !startDate.isEmpty())
                cc.setStartDate(LocalDate.parse(startDate));

            String endDate = request.getParameter("end_date");
            if (endDate != null && !endDate.isEmpty())
                cc.setEndDate(LocalDate.parse(endDate));

            cc.setStatus(request.getParameter("status"));

            courseClassDAO.updateCourseClass(cc);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/course-classes");
    }

    private void deleteCourseClass(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long id = Long.parseLong(request.getParameter("id"));
            courseClassDAO.deleteCourseClass(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/course-classes");
    }
}
