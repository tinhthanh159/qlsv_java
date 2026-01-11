package dao;

import model.Major;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MajorDAO {

    public List<Major> getAllMajors() {
        List<Major> list = new ArrayList<>();
        String sql = "SELECT m.*, f.name as faculty_name FROM majors m LEFT JOIN faculties f ON m.faculty_id = f.id WHERE m.deleted_at IS NULL";

        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Major m = new Major();
                m.setId(rs.getLong("id"));
                m.setFacultyId(rs.getLong("faculty_id"));
                m.setCode(rs.getString("code"));
                m.setName(rs.getString("name"));
                m.setDescription(rs.getString("description"));
                m.setStatus(rs.getString("status"));
                m.setFacultyName(rs.getString("faculty_name"));
                m.setCreatedAt(
                        rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
                list.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Major getMajorById(long id) {
        String sql = "SELECT m.*, f.name as faculty_name FROM majors m LEFT JOIN faculties f ON m.faculty_id = f.id WHERE m.id = ? AND m.deleted_at IS NULL";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Major m = new Major();
                    m.setId(rs.getLong("id"));
                    m.setFacultyId(rs.getLong("faculty_id"));
                    m.setCode(rs.getString("code"));
                    m.setName(rs.getString("name"));
                    m.setDescription(rs.getString("description"));
                    m.setStatus(rs.getString("status"));
                    m.setFacultyName(rs.getString("faculty_name"));
                    return m;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void addMajor(Major m) {
        String sql = "INSERT INTO majors (faculty_id, code, name, description, status, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, m.getFacultyId());
            ps.setString(2, m.getCode());
            ps.setString(3, m.getName());
            ps.setString(4, m.getDescription());
            ps.setString(5, m.getStatus());
            ps.setTimestamp(6, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateMajor(Major m) {
        String sql = "UPDATE majors SET faculty_id=?, code=?, name=?, description=?, status=?, updated_at=? WHERE id=?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, m.getFacultyId());
            ps.setString(2, m.getCode());
            ps.setString(3, m.getName());
            ps.setString(4, m.getDescription());
            ps.setString(5, m.getStatus());
            ps.setTimestamp(6, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setLong(7, m.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteMajor(long id) {
        String sql = "UPDATE majors SET deleted_at=? WHERE id=?";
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
