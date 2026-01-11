package dao;

import model.Lecturer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LecturerDAO {

    public List<Lecturer> getAllLecturers() {
        List<Lecturer> list = new ArrayList<>();
        String sql = "SELECT l.*, f.name as faculty_name " +
                "FROM lecturers l " +
                "LEFT JOIN faculties f ON l.faculty_id = f.id " +
                "WHERE l.deleted_at IS NULL";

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

    public Lecturer getLecturerById(long id) {
        String sql = "SELECT l.*, f.name as faculty_name " +
                "FROM lecturers l " +
                "LEFT JOIN faculties f ON l.faculty_id = f.id " +
                "WHERE l.id = ? AND l.deleted_at IS NULL";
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

    private Lecturer mapRow(ResultSet rs) throws SQLException {
        Lecturer l = new Lecturer();
        l.setId(rs.getLong("id"));
        l.setUserId(rs.getLong("user_id"));
        if (rs.wasNull())
            l.setUserId(null);

        l.setLecturerCode(rs.getString("lecturer_code"));
        l.setFullName(rs.getString("full_name"));
        l.setGender(rs.getString("gender"));
        l.setDob(rs.getDate("dob") != null ? rs.getDate("dob").toLocalDate() : null);
        l.setPhone(rs.getString("phone"));
        l.setEmail(rs.getString("email"));
        l.setAcademicTitle(rs.getString("academic_title"));
        l.setDegree(rs.getString("degree"));
        l.setFacultyId(rs.getLong("faculty_id"));
        l.setStatus(rs.getString("status"));
        l.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);

        l.setFacultyName(rs.getString("faculty_name"));
        return l;
    }

    public void addLecturer(Lecturer l) {
        String sql = "INSERT INTO lecturers (lecturer_code, full_name, gender, dob, phone, email, academic_title, degree, faculty_id, status, created_at) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getLecturerCode());
            ps.setString(2, l.getFullName());
            ps.setString(3, l.getGender());
            ps.setDate(4, l.getDob() != null ? Date.valueOf(l.getDob()) : null);
            ps.setString(5, l.getPhone());
            ps.setString(6, l.getEmail());
            ps.setString(7, l.getAcademicTitle());
            ps.setString(8, l.getDegree());
            ps.setLong(9, l.getFacultyId());
            ps.setString(10, l.getStatus());
            ps.setTimestamp(11, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateLecturer(Lecturer l) {
        String sql = "UPDATE lecturers SET lecturer_code=?, full_name=?, gender=?, dob=?, phone=?, email=?, academic_title=?, degree=?, faculty_id=?, status=?, updated_at=? WHERE id=?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, l.getLecturerCode());
            ps.setString(2, l.getFullName());
            ps.setString(3, l.getGender());
            ps.setDate(4, l.getDob() != null ? Date.valueOf(l.getDob()) : null);
            ps.setString(5, l.getPhone());
            ps.setString(6, l.getEmail());
            ps.setString(7, l.getAcademicTitle());
            ps.setString(8, l.getDegree());
            ps.setLong(9, l.getFacultyId());
            ps.setString(10, l.getStatus());
            ps.setTimestamp(11, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setLong(12, l.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteLecturer(long id) {
        String sql = "UPDATE lecturers SET deleted_at=? WHERE id=?";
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
