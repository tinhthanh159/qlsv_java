package controller;

import dao.GradeDAO;
import dao.CourseClassDAO;
import dao.EnrollmentDAO;
import model.Grade;
import model.CourseClass;
import model.CourseClassStudent;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "GradeServlet", urlPatterns = { "/grades", "/grades/enter", "/grades/save", "/grades/export",
        "/grades/import" })
@jakarta.servlet.annotation.MultipartConfig
public class GradeServlet extends HttpServlet {
    private GradeDAO gradeDAO = new GradeDAO();
    private CourseClassDAO courseClassDAO = new CourseClassDAO();
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private service.ExcelService excelService = new service.ExcelService();

    private dao.StudentDAO studentDAO = new dao.StudentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/grades/enter":
                showEnterGradesForm(request, response);
                break;
            case "/grades/export":
                exportGrades(request, response);
                break;
            default:
                model.User user = (model.User) request.getSession().getAttribute("user");
                if (user != null && "student".equalsIgnoreCase(user.getRole())) {
                    showStudentTranscript(request, response);
                } else {
                    listGradesDashboard(request, response);
                }
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/grades/save":
                saveGrades(request, response);
                break;
            case "/grades/import":
                importGrades(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                break;
        }
    }

    // Student Transcript Logic
    private void showStudentTranscript(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        model.User user = (model.User) request.getSession().getAttribute("user");
        model.Student student = studentDAO.getStudentByUserId(user.getId());

        // Fallback email check
        if (student == null && user.getEmail() != null) {
            student = studentDAO.getStudentByEmail(user.getEmail());
        }

        if (student != null) {
            System.out.println("DEBUG: Fetching Grades for Student ID=" + student.getId());
            List<Grade> grades = gradeDAO.getGradesByStudentId(student.getId());
            System.out.println("DEBUG: Found " + (grades != null ? grades.size() : "null") + " grades");

            // Calculate CPA (Cumulative GPA)
            double weightedSum = 0;
            int totalCredits = 0;

            for (Grade g : grades) {
                if (g.getGpa() != null) {
                    int c = (g.getCredits() > 0) ? g.getCredits() : 1;
                    weightedSum += g.getGpa() * c;
                    totalCredits += c;
                }
            }

            double cpa = (totalCredits > 0) ? (weightedSum / totalCredits) : 0.0;
            System.out.println("DEBUG: Calculated CPA=" + cpa);

            request.setAttribute("grades", grades);
            request.setAttribute("cpa", String.format("%.2f", cpa));

            request.getRequestDispatcher("/grades/transcript.jsp").forward(request, response);
        } else {
            System.out.println("DEBUG: Student not found for User " + user.getId());
            response.sendRedirect(request.getContextPath() + "/home");
        }
    }

    private void listGradesDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<CourseClass> courseClasses = courseClassDAO.getAllCourseClasses();
        request.setAttribute("courseClasses", courseClasses);
        // This was previously /grades/index.jsp, but that file was overwritten by the
        // student transcript.
        // We probably need to restore the teacher dashboard view or create a new one.
        // For now, let's point it to a specific teacher dashboard file to avoid
        // confusion.
        request.getRequestDispatcher("/grades/dashboard.jsp").forward(request, response);
    }

    private void showEnterGradesForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            long classId = Long.parseLong(request.getParameter("class_id"));

            CourseClass courseClass = courseClassDAO.getCourseClassById(classId);
            List<CourseClassStudent> students = enrollmentDAO.getStudentsByClassId(classId);

            // Map<String, Grade> - Keyed by Student ID (String) for reliable JSP EL lookup
            Map<String, Grade> scoreMap = new HashMap<>();

            // Fetch all grades for this class
            List<Grade> grades = gradeDAO.getGradesByClassId(classId);
            for (Grade g : grades) {
                scoreMap.put(String.valueOf(g.getStudentId()), g);
            }

            request.setAttribute("courseClass", courseClass);
            request.setAttribute("students", students);
            request.setAttribute("scoreMap", scoreMap);
            // No types needed

            request.getRequestDispatcher("/grades/enter.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("Error retrieving grade data", e);
        }
    }

    private void saveGrades(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long classId = Long.parseLong(request.getParameter("class_id"));
            List<CourseClassStudent> students = enrollmentDAO.getStudentsByClassId(classId);

            for (CourseClassStudent s : students) {
                String attStr = request.getParameter("score_attendance_" + s.getStudentId());
                String midStr = request.getParameter("score_midterm_" + s.getStudentId());
                String finStr = request.getParameter("score_finalScore_" + s.getStudentId());

                Grade g = new Grade();
                g.setCourseClassId(classId);
                g.setStudentId(s.getStudentId());

                if (attStr != null && !attStr.isEmpty())
                    g.setAttendanceScore(Double.parseDouble(attStr));
                if (midStr != null && !midStr.isEmpty())
                    g.setMidtermScore(Double.parseDouble(midStr));
                if (finStr != null && !finStr.isEmpty())
                    g.setFinalScore(Double.parseDouble(finStr));

                calculateAndSave(g);
            }
            response.sendRedirect(request.getContextPath() + "/grades/enter?class_id=" + classId);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/grades");
        }
    }

    private void importGrades(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        try {
            long classId = Long.parseLong(request.getParameter("class_id"));
            jakarta.servlet.http.Part filePart = request.getPart("file");

            if (filePart != null && filePart.getSize() > 0) {
                List<CourseClassStudent> students = enrollmentDAO.getStudentsByClassId(classId);
                Map<String, Long> codeToIdMap = new HashMap<>();
                for (CourseClassStudent s : students) {
                    codeToIdMap.put(s.getStudentCode(), s.getStudentId());
                }

                List<Grade> importedGrades = excelService.parseGrades(filePart.getInputStream(), classId, codeToIdMap);

                for (Grade g : importedGrades) {
                    calculateAndSave(g);
                }
            }
            response.sendRedirect(request.getContextPath() + "/grades/enter?class_id=" + classId);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Import failed: " + e.getMessage());
        }
    }

    private void exportGrades(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long classId = Long.parseLong(request.getParameter("class_id"));
            CourseClass courseClass = courseClassDAO.getCourseClassById(classId);
            List<CourseClassStudent> students = enrollmentDAO.getStudentsByClassId(classId);
            List<Grade> grades = gradeDAO.getGradesByClassId(classId);

            // Prepare data for export
            // We want a list of maps combining Student info + Grade info
            java.util.List<Map<String, Object>> exportData = new java.util.ArrayList<>();
            Map<Long, Grade> gradeMap = new HashMap<>();
            for (Grade g : grades)
                gradeMap.put(g.getStudentId(), g);

            for (CourseClassStudent s : students) {
                Map<String, Object> row = new HashMap<>();
                row.put("studentCode", s.getStudentCode());
                row.put("studentName", s.getStudentName());

                Grade g = gradeMap.get(s.getStudentId());
                if (g != null) {
                    row.put("attendanceScore", g.getAttendanceScore());
                    row.put("midtermScore", g.getMidtermScore());
                    row.put("finalScore", g.getFinalScore());
                    row.put("totalScore", g.getTotalScore());
                    row.put("gpa", g.getGpa());
                    row.put("letterGrade", g.getLetterGrade());
                    row.put("status", g.getStatus());
                }
                exportData.add(row);
            }

            byte[] excelBytes = excelService.exportGrades(courseClass, exportData);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"BangDiem_" + courseClass.getCourseName() + ".xlsx\"");
            response.setContentLength(excelBytes.length);
            response.getOutputStream().write(excelBytes);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Export failed");
        }
    }

    private void calculateAndSave(Grade g) {
        // Recalculate Total, GPA, Letter, Status
        if (g.getAttendanceScore() != null && g.getMidtermScore() != null && g.getFinalScore() != null) {
            double total = (g.getAttendanceScore() * 0.1) + (g.getMidtermScore() * 0.3)
                    + (g.getFinalScore() * 0.6);
            g.setTotalScore(total);

            // GPA & Letter Logic (Simple version matching JS)
            if (total >= 9.0) {
                g.setGpa(4.0);
                g.setLetterGrade("A+");
                g.setStatus("Đạt");
            } else if (total >= 8.5) {
                g.setGpa(4.0);
                g.setLetterGrade("A");
                g.setStatus("Đạt");
            } else if (total >= 8.0) {
                g.setGpa(3.5);
                g.setLetterGrade("B+");
                g.setStatus("Đạt");
            } else if (total >= 7.0) {
                g.setGpa(3.0);
                g.setLetterGrade("B");
                g.setStatus("Đạt");
            } else if (total >= 6.5) {
                g.setGpa(2.5);
                g.setLetterGrade("C+");
                g.setStatus("Đạt");
            } else if (total >= 5.5) {
                g.setGpa(2.0);
                g.setLetterGrade("C");
                g.setStatus("Đạt");
            } else if (total >= 5.0) {
                g.setGpa(1.5);
                g.setLetterGrade("D+");
                g.setStatus("Đạt");
            } else if (total >= 4.0) {
                g.setGpa(1.0);
                g.setLetterGrade("D");
                g.setStatus("Đạt");
            } else {
                g.setGpa(0.0);
                g.setLetterGrade("F");
                g.setStatus("Trượt");
            }
        }
        gradeDAO.saveGrade(g);
    }
}
