package dao;

import model.CourseClassStudent;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {

    public List<CourseClassStudent> getStudentsByClassId(long courseClassId) {
        List<CourseClassStudent> list = new ArrayList<>();
        String sql = "SELECT ccs.*, s.full_name, s.student_code, c.name as class_name " +
                "FROM course_class_student ccs " +
                "JOIN students s ON ccs.student_id = s.id " +
                "LEFT JOIN classes c ON s.class_id = c.id " +
                "WHERE ccs.course_class_id = ?";

        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseClassId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CourseClassStudent ccs = new CourseClassStudent();
                    ccs.setId(rs.getLong("id"));
                    ccs.setCourseClassId(rs.getLong("course_class_id"));
                    ccs.setStudentId(rs.getLong("student_id"));
                    ccs.setEnrolledAt(
                            rs.getTimestamp("enrolled_at") != null ? rs.getTimestamp("enrolled_at").toLocalDateTime()
                                    : null);
                    ccs.setStatus(rs.getString("status"));
                    ccs.setCreatedAt(
                            rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime()
                                    : null);

                    ccs.setStudentName(rs.getString("full_name"));
                    ccs.setStudentCode(rs.getString("student_code"));
                    ccs.setStudentClass(rs.getString("class_name"));
                    list.add(ccs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // New method for Student Dashboard
    public List<model.CourseClass> getClassesByStudentId(long studentId) {
        List<model.CourseClass> list = new ArrayList<>();
        String sql = "SELECT cc.*, c.name as course_name, c.code as course_code, l.full_name as lecturer_name " +
                "FROM course_class_student ccs " +
                "JOIN course_classes cc ON ccs.course_class_id = cc.id " +
                "JOIN courses c ON cc.course_id = c.id " +
                "LEFT JOIN lecturers l ON cc.lecturer_id = l.id " +
                "WHERE ccs.student_id = ? AND ccs.status = 'enrolled' AND cc.deleted_at IS NULL";

        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.CourseClass cc = new model.CourseClass();
                    cc.setId(rs.getLong("id"));
                    cc.setCourseId(rs.getLong("course_id"));
                    cc.setLecturerId(rs.getLong("lecturer_id"));
                    cc.setClassroom(rs.getString("classroom"));
                    cc.setSemester(rs.getString("semester"));
                    cc.setSchoolYear(rs.getString("school_year"));
                    cc.setDayOfWeek(rs.getString("day_of_week"));
                    cc.setPeriodFrom(rs.getString("period_from"));
                    cc.setPeriodTo(rs.getString("period_to"));
                    cc.setStartDate(rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : null);
                    cc.setEndDate(rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : null);
                    cc.setStatus(rs.getString("status"));

                    cc.setCourseName(rs.getString("course_name"));
                    cc.setCourseCode(rs.getString("course_code"));
                    cc.setLecturerName(rs.getString("lecturer_name"));
                    list.add(cc);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void enrollStudent(long courseClassId, long studentId) {
        String sql = "INSERT INTO course_class_student (course_class_id, student_id, enrolled_at, status) VALUES (?, ?, ?, 'enrolled')";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseClassId);
            ps.setLong(2, studentId);
            ps.setTimestamp(3, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void removeStudent(long id) {
        String sql = "DELETE FROM course_class_student WHERE id = ?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
