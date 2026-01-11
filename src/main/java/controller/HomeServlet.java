package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "HomeServlet", urlPatterns = { "/home", "/dashboard" })
public class HomeServlet extends HttpServlet {
  private dao.StatisticsDAO statsDAO = new dao.StatisticsDAO();
  private dao.StudentDAO studentDAO = new dao.StudentDAO();
  private dao.EnrollmentDAO enrollmentDAO = new dao.EnrollmentDAO();
  private dao.GradeDAO gradeDAO = new dao.GradeDAO();

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    model.User user = (model.User) request.getSession().getAttribute("user");

    if (user != null && "student".equalsIgnoreCase(user.getRole())) {
      // ----- STUDENT DASHBOARD LOGIC -----
      model.Student student = studentDAO.getStudentByUserId(user.getId());

      // Fallback: Try to find by Email if UserId link is missing
      if (student == null && user.getEmail() != null) {
        student = studentDAO.getStudentByEmail(user.getEmail());
      }

      if (student != null) {
        request.setAttribute("studentById", student);

        // My Classes (and Scheduled Today)
        java.util.List<model.CourseClass> myClasses = enrollmentDAO.getClassesByStudentId(student.getId());
        request.setAttribute("myClasses", myClasses);

        // Filter Today's classes
        // Filter Today's classes (Original Logic kept for reference, but likely
        // replaced by Timetable below)

        // --- TIMETABLE PROCESSING ---
        // Map<String, CourseClass> -> e.g. "T2_1" (Thứ 2, Tiết 1) -> Class
        java.util.Map<String, model.CourseClass> timetable = new java.util.HashMap<>();
        // Set<String> -> "T2_2", "T2_3" (Skipped slots due to rowspan)
        java.util.Set<String> skippedSlots = new java.util.HashSet<>();

        for (model.CourseClass cc : myClasses) {
          String dbDay = cc.getDayOfWeek();
          // Normalize Day: "Thứ 2" -> 2, "7" -> 7, "Chủ nhật" -> 8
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
            continue; // Invalid day

          // Parse Periods: "2", "4" (From, To)
          try {
            int pStart = Integer.parseInt(cc.getPeriodFrom());
            int pEnd = Integer.parseInt(cc.getPeriodTo());

            // Store Key: "D{day}_P{period}"
            // Example: Day 2, Period 1 -> "D2_P1"
            timetable.put("D" + dayIndex + "_P" + pStart, cc);

            // Mark subsequent slots as SKIPPED
            for (int i = pStart + 1; i <= pEnd; i++) {
              skippedSlots.add("D" + dayIndex + "_P" + i);
            }
          } catch (NumberFormatException e) {
            System.out.println("Invalid period format for class " + cc.getId());
          }
        }

        request.setAttribute("timetable", timetable);
        request.setAttribute("skippedSlots", skippedSlots);
        // -----------------------------

        // Keep todayClasses logic for now just in case
        java.util.List<model.CourseClass> todayClasses = new java.util.ArrayList<>();
        // ... (Keep existing simple logic or remove if replacing UI entirely)
        // Let's keep existing logic minimal
        java.time.LocalDate today = java.time.LocalDate.now();
        int dayOfWeekValue = today.getDayOfWeek().getValue();
        int vietnamDay = (dayOfWeekValue == 7) ? 8 : (dayOfWeekValue + 1);
        String targetDay = String.valueOf(vietnamDay);

        for (model.CourseClass cc : myClasses) {
          String dbDay = cc.getDayOfWeek();
          // Simple exact digit match
          if (dbDay != null && (dbDay.replaceAll("[^0-9]", "").equals(targetDay)
              || (dayOfWeekValue == 7 && dbDay.toLowerCase().contains("chủ nhật")))) {
            todayClasses.add(cc);
          }
        }
        request.setAttribute("todayClasses", todayClasses);

        // Cumulative GPA
        java.util.List<model.Grade> grades = gradeDAO.getGradesByStudentId(student.getId());
        double totalGpa = 0;
        int count = 0;
        for (model.Grade g : grades) {
          if (g.getGpa() != null) {
            totalGpa += g.getGpa();
            count++;
          }
        }
        double cumulativeGpa = count > 0 ? totalGpa / count : 0.0;
        request.setAttribute("cumulativeGpa", Math.round(cumulativeGpa * 100.0) / 100.0);

        // Notifications (Mock Data to match Blade template structure)
        java.util.List<java.util.Map<String, Object>> notifications = new java.util.ArrayList<>();

        java.util.Map<String, Object> n1 = new java.util.HashMap<>();
        n1.put("title", "Thông báo nộp học phí HK1");
        n1.put("time", "6 days ago"); // mimic created_at->diffForHumans()
        n1.put("message",
            "Nhà trường thông báo thời hạn nộp học phí học kỳ 1 năm học 2024-2025. Sinh viên vui lòng hoàn thành trước ngày 30/12.");
        n1.put("sender_name", "Phòng Tài Vụ");
        n1.put("sender_role", "Admin");
        notifications.add(n1);

        java.util.Map<String, Object> n2 = new java.util.HashMap<>();
        n2.put("title", "Đăng ký tín chỉ đợt 2");
        n2.put("time", "2 days ago");
        n2.put("message",
            "Hệ thống sẽ mở cổng đăng ký tín chỉ bổ sung bắt đầu từ 8h00 ngày 15/12. Lưu ý kiểm tra kỹ lịch học trước khi đăng ký.");
        n2.put("sender_name", "Phòng Đào Tạo");
        n2.put("sender_role", "Admin");
        notifications.add(n2);

        java.util.Map<String, Object> n3 = new java.util.HashMap<>();
        n3.put("title", "Lịch nghỉ Tết Nguyên Đán");
        n3.put("time", "1 hour ago");
        n3.put("message",
            "Thời gian nghỉ Tết Nguyên Đán bắt đầu từ 20/01/2025 đến hết 05/02/2025. Chúc các em sinh viên và gia đình năm mới an khang thịnh vượng.");
        n3.put("sender_name", "Ban Giám Hiệu");
        n3.put("sender_role", "Quản lý");
        notifications.add(n3);

        request.setAttribute("notifications", notifications);

        request.getRequestDispatcher("/common/home.jsp").forward(request, response);
        return;
      }
    }

    // ----- ADMIN/STAFF DASHBOARD LOGIC -----
    request.setAttribute("pageTitle", "Dashboard");
    request.setAttribute("studentCount", statsDAO.countStudents());
    request.setAttribute("lecturerCount", statsDAO.countLecturers());
    request.setAttribute("courseCount", statsDAO.countCourses());
    request.setAttribute("classCount", statsDAO.countClasses());

    request.getRequestDispatcher("/common/home.jsp").forward(request, response);
  }
}
