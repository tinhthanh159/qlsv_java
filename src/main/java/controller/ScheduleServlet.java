package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import model.CourseClass;

@WebServlet(name = "ScheduleServlet", urlPatterns = { "/schedule" })
public class ScheduleServlet extends HttpServlet {
    private dao.EnrollmentDAO enrollmentDAO = new dao.EnrollmentDAO();
    private dao.StudentDAO studentDAO = new dao.StudentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        model.User user = (model.User) request.getSession().getAttribute("user");
        if (user == null || !"student".equalsIgnoreCase(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Get Student
        model.Student student = studentDAO.getStudentByUserId(user.getId());
        if (student == null && user.getEmail() != null) {
            student = studentDAO.getStudentByEmail(user.getEmail());
        }

        if (student != null) {
            List<CourseClass> myClasses = enrollmentDAO.getClassesByStudentId(student.getId());

            // --- TIMETABLE PROCESSING ---
            Map<String, CourseClass> timetable = new HashMap<>();
            Set<String> skippedSlots = new HashSet<>();

            for (CourseClass cc : myClasses) {
                String dbDay = cc.getDayOfWeek();
                int dayIndex = -1;
                if (dbDay != null) {
                    String dDigits = dbDay.replaceAll("[^0-9]", "");
                    if (!dDigits.isEmpty()) {
                        dayIndex = Integer.parseInt(dDigits);
                    } else if (dbDay.toLowerCase().contains("chủ nhật") || dbDay.equalsIgnoreCase("cn")) {
                        dayIndex = 8;
                    }
                }

                if (dayIndex == -1)
                    continue;

                try {
                    int pStart = Integer.parseInt(cc.getPeriodFrom());
                    int pEnd = Integer.parseInt(cc.getPeriodTo());

                    timetable.put("D" + dayIndex + "_P" + pStart, cc);
                    for (int i = pStart + 1; i <= pEnd; i++) {
                        skippedSlots.add("D" + dayIndex + "_P" + i);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid period format for class " + cc.getId());
                }
            }

            request.setAttribute("timetable", timetable);
            request.setAttribute("skippedSlots", skippedSlots);
            request.getRequestDispatcher("/schedule/index.jsp").forward(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/home");
        }
    }
}
