package dao;

import model.Clazz;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClassDAO {

    public List<Clazz> getAllClasses() {
        List<Clazz> list = new ArrayList<>();
        String sql = "SELECT c.*, m.name as major_name FROM classes c LEFT JOIN majors m ON c.major_id = m.id WHERE c.deleted_at IS NULL";

        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Clazz c = new Clazz();
                c.setId(rs.getLong("id"));
                c.setMajorId(rs.getLong("major_id"));
                c.setCode(rs.getString("code"));
                c.setName(rs.getString("name"));
                c.setCourseYear(rs.getString("course_year"));
                c.setDescription(rs.getString("description"));
                c.setStatus(rs.getString("status"));
                c.setMajorName(rs.getString("major_name"));
                c.setCreatedAt(
                        rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
                list.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Clazz getClassById(long id) {
        String sql = "SELECT c.*, m.name as major_name FROM classes c LEFT JOIN majors m ON c.major_id = m.id WHERE c.id = ? AND c.deleted_at IS NULL";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Clazz c = new Clazz();
                    c.setId(rs.getLong("id"));
                    c.setMajorId(rs.getLong("major_id"));
                    c.setCode(rs.getString("code"));
                    c.setName(rs.getString("name"));
                    c.setCourseYear(rs.getString("course_year"));
                    c.setDescription(rs.getString("description"));
                    c.setStatus(rs.getString("status"));
                    c.setMajorName(rs.getString("major_name"));
                    return c;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void addClass(Clazz c) {
        String sql = "INSERT INTO classes (major_id, code, name, course_year, description, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, c.getMajorId());
            ps.setString(2, c.getCode());
            ps.setString(3, c.getName());
            ps.setString(4, c.getCourseYear());
            ps.setString(5, c.getDescription());
            ps.setString(6, c.getStatus());
            ps.setTimestamp(7, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateClass(Clazz c) {
        String sql = "UPDATE classes SET major_id=?, code=?, name=?, course_year=?, description=?, status=?, updated_at=? WHERE id=?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, c.getMajorId());
            ps.setString(2, c.getCode());
            ps.setString(3, c.getName());
            ps.setString(4, c.getCourseYear());
            ps.setString(5, c.getDescription());
            ps.setString(6, c.getStatus());
            ps.setTimestamp(7, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setLong(8, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteClass(long id) {
        String sql = "UPDATE classes SET deleted_at=? WHERE id=?";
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
