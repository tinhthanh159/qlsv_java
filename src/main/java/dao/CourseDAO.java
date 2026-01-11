package dao;

import model.Course;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT c.*, m.name as major_name " +
                "FROM courses c " +
                "LEFT JOIN majors m ON c.major_id = m.id " +
                "WHERE c.deleted_at IS NULL";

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

    public Course getCourseById(long id) {
        String sql = "SELECT c.*, m.name as major_name " +
                "FROM courses c " +
                "LEFT JOIN majors m ON c.major_id = m.id " +
                "WHERE c.id = ? AND c.deleted_at IS NULL";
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

    private Course mapRow(ResultSet rs) throws SQLException {
        Course c = new Course();
        c.setId(rs.getLong("id"));
        c.setMajorId(rs.getLong("major_id"));
        c.setCode(rs.getString("code"));
        c.setName(rs.getString("name"));
        c.setNumberOfCredits(rs.getInt("number_of_credits"));
        c.setTheoryHours(rs.getInt("theory_hours"));
        c.setPracticeHours(rs.getInt("practice_hours"));
        c.setDescription(rs.getString("description"));
        c.setStatus(rs.getString("status"));
        c.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);

        c.setMajorName(rs.getString("major_name"));
        return c;
    }

    public void addCourse(Course c) {
        String sql = "INSERT INTO courses (major_id, code, name, number_of_credits, theory_hours, practice_hours, description, status, created_at) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, c.getMajorId());
            ps.setString(2, c.getCode());
            ps.setString(3, c.getName());
            ps.setInt(4, c.getNumberOfCredits());
            ps.setInt(5, c.getTheoryHours());
            ps.setInt(6, c.getPracticeHours());
            ps.setString(7, c.getDescription());
            ps.setString(8, c.getStatus());
            ps.setTimestamp(9, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateCourse(Course c) {
        String sql = "UPDATE courses SET major_id=?, code=?, name=?, number_of_credits=?, theory_hours=?, practice_hours=?, description=?, status=?, updated_at=? WHERE id=?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, c.getMajorId());
            ps.setString(2, c.getCode());
            ps.setString(3, c.getName());
            ps.setInt(4, c.getNumberOfCredits());
            ps.setInt(5, c.getTheoryHours());
            ps.setInt(6, c.getPracticeHours());
            ps.setString(7, c.getDescription());
            ps.setString(8, c.getStatus());
            ps.setTimestamp(9, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setLong(10, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteCourse(long id) {
        String sql = "UPDATE courses SET deleted_at=? WHERE id=?";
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
