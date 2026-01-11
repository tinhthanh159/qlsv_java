package dao;

import model.CourseClass;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseClassDAO {

    public List<CourseClass> getAllCourseClasses() {
        List<CourseClass> list = new ArrayList<>();
        String sql = "SELECT cc.*, c.name as course_name, l.full_name as lecturer_name " +
                "FROM course_classes cc " +
                "LEFT JOIN courses c ON cc.course_id = c.id " +
                "LEFT JOIN lecturers l ON cc.lecturer_id = l.id " +
                "WHERE cc.deleted_at IS NULL";

        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public CourseClass getCourseClassById(long id) {
        String sql = "SELECT cc.*, c.name as course_name, l.full_name as lecturer_name " +
                "FROM course_classes cc " +
                "LEFT JOIN courses c ON cc.course_id = c.id " +
                "LEFT JOIN lecturers l ON cc.lecturer_id = l.id " +
                "WHERE cc.id = ? AND cc.deleted_at IS NULL";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private CourseClass mapRow(ResultSet rs) throws SQLException {
        CourseClass cc = new CourseClass();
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
        cc.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);

        cc.setCourseName(rs.getString("course_name"));
        cc.setLecturerName(rs.getString("lecturer_name"));
        return cc;
    }

    public void addCourseClass(CourseClass cc) {
        String sql = "INSERT INTO course_classes (course_id, lecturer_id, classroom, semester, school_year, day_of_week, period_from, period_to, start_date, end_date, status, created_at) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, cc.getCourseId());
            ps.setLong(2, cc.getLecturerId());
            ps.setString(3, cc.getClassroom());
            ps.setString(4, cc.getSemester());
            ps.setString(5, cc.getSchoolYear());
            ps.setString(6, cc.getDayOfWeek());
            ps.setString(7, cc.getPeriodFrom());
            ps.setString(8, cc.getPeriodTo());
            ps.setDate(9, cc.getStartDate() != null ? Date.valueOf(cc.getStartDate()) : null);
            ps.setDate(10, cc.getEndDate() != null ? Date.valueOf(cc.getEndDate()) : null);
            ps.setString(11, cc.getStatus());
            ps.setTimestamp(12, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateCourseClass(CourseClass cc) {
        String sql = "UPDATE course_classes SET course_id=?, lecturer_id=?, classroom=?, semester=?, school_year=?, day_of_week=?, period_from=?, period_to=?, start_date=?, end_date=?, status=?, updated_at=? WHERE id=?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, cc.getCourseId());
            ps.setLong(2, cc.getLecturerId());
            ps.setString(3, cc.getClassroom());
            ps.setString(4, cc.getSemester());
            ps.setString(5, cc.getSchoolYear());
            ps.setString(6, cc.getDayOfWeek());
            ps.setString(7, cc.getPeriodFrom());
            ps.setString(8, cc.getPeriodTo());
            ps.setDate(9, cc.getStartDate() != null ? Date.valueOf(cc.getStartDate()) : null);
            ps.setDate(10, cc.getEndDate() != null ? Date.valueOf(cc.getEndDate()) : null);
            ps.setString(11, cc.getStatus());
            ps.setTimestamp(12, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setLong(13, cc.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteCourseClass(long id) {
        String sql = "UPDATE course_classes SET deleted_at=? WHERE id=?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
