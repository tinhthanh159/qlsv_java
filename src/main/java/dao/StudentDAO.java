package dao;

import model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.*, c.name as class_name, m.name as major_name, f.name as faculty_name " +
                "FROM students s " +
                "LEFT JOIN classes c ON s.class_id = c.id " +
                "LEFT JOIN majors m ON s.major_id = m.id " +
                "LEFT JOIN faculties f ON s.faculty_id = f.id " +
                "WHERE s.deleted_at IS NULL";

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

    public Student getStudentById(long id) {
        String sql = "SELECT s.*, c.name as class_name, m.name as major_name, f.name as faculty_name " +
                "FROM students s " +
                "LEFT JOIN classes c ON s.class_id = c.id " +
                "LEFT JOIN majors m ON s.major_id = m.id " +
                "LEFT JOIN faculties f ON s.faculty_id = f.id " +
                "WHERE s.id = ? AND s.deleted_at IS NULL";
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

    public Student getStudentByUserId(long userId) {
        String sql = "SELECT s.*, c.name as class_name, m.name as major_name, f.name as faculty_name " +
                "FROM students s " +
                "LEFT JOIN classes c ON s.class_id = c.id " +
                "LEFT JOIN majors m ON s.major_id = m.id " +
                "LEFT JOIN faculties f ON s.faculty_id = f.id " +
                "WHERE s.user_id = ? AND s.deleted_at IS NULL";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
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

    public Student getStudentByEmail(String email) {
        String sql = "SELECT s.*, c.name as class_name, m.name as major_name, f.name as faculty_name " +
                "FROM students s " +
                "LEFT JOIN classes c ON s.class_id = c.id " +
                "LEFT JOIN majors m ON s.major_id = m.id " +
                "LEFT JOIN faculties f ON s.faculty_id = f.id " +
                "WHERE s.email = ? AND s.deleted_at IS NULL";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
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

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getLong("id"));
        s.setUserId(rs.getLong("user_id"));
        if (rs.wasNull())
            s.setUserId(null);

        s.setStudentCode(rs.getString("student_code"));
        s.setFullName(rs.getString("full_name"));
        s.setGender(rs.getString("gender"));
        s.setDob(rs.getDate("dob") != null ? rs.getDate("dob").toLocalDate() : null);
        s.setPhone(rs.getString("phone"));
        s.setEmail(rs.getString("email"));
        s.setAvatar(rs.getString("avatar"));
        s.setAddress(rs.getString("address"));
        s.setClassId(rs.getLong("class_id"));
        s.setMajorId(rs.getLong("major_id"));
        s.setFacultyId(rs.getLong("faculty_id"));
        s.setStatus(rs.getString("status"));
        s.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);

        s.setClassName(rs.getString("class_name"));
        s.setMajorName(rs.getString("major_name"));
        s.setFacultyName(rs.getString("faculty_name"));
        return s;
    }

    public void addStudent(Student s) {
        String sql = "INSERT INTO students (student_code, full_name, gender, dob, phone, email, address, class_id, major_id, faculty_id, status, created_at) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getStudentCode());
            ps.setString(2, s.getFullName());
            ps.setString(3, s.getGender());
            ps.setDate(4, s.getDob() != null ? Date.valueOf(s.getDob()) : null);
            ps.setString(5, s.getPhone());
            ps.setString(6, s.getEmail());
            ps.setString(7, s.getAddress());
            ps.setLong(8, s.getClassId());
            ps.setLong(9, s.getMajorId());
            ps.setLong(10, s.getFacultyId());
            ps.setString(11, s.getStatus());
            ps.setTimestamp(12, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateStudent(Student s) {
        String sql = "UPDATE students SET student_code=?, full_name=?, gender=?, dob=?, phone=?, email=?, address=?, class_id=?, major_id=?, faculty_id=?, status=?, updated_at=? WHERE id=?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getStudentCode());
            ps.setString(2, s.getFullName());
            ps.setString(3, s.getGender());
            ps.setDate(4, s.getDob() != null ? Date.valueOf(s.getDob()) : null);
            ps.setString(5, s.getPhone());
            ps.setString(6, s.getEmail());
            ps.setString(7, s.getAddress());
            ps.setLong(8, s.getClassId());
            ps.setLong(9, s.getMajorId());
            ps.setLong(10, s.getFacultyId());
            ps.setString(11, s.getStatus());
            ps.setTimestamp(12, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setLong(13, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteStudent(long id) {
        String sql = "UPDATE students SET deleted_at=? WHERE id=?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateAvatar(long studentId, String avatarPath) {
        String sql = "UPDATE students SET avatar = ?, updated_at = ? WHERE id = ?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, avatarPath);
            ps.setTimestamp(2, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setLong(3, studentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
