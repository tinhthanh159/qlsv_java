package dao;

import model.Grade;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GradeDAO {

    public List<Grade> getGradesByClassId(long classId) {
        List<Grade> list = new ArrayList<>();
        String sql = "SELECT g.*, s.full_name, s.student_code " +
                "FROM grades g " +
                "JOIN students s ON g.student_id = s.id " +
                "WHERE g.course_class_id = ? ";

        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Grade> getGradesByStudentId(long studentId) {
        List<Grade> list = new ArrayList<>();
        String sql = "SELECT g.*, s.full_name, s.student_code, c.name as course_name, c.code as course_code, c.number_of_credits as credits "
                +
                "FROM grades g " +
                "JOIN students s ON g.student_id = s.id " +
                "JOIN course_classes cc ON g.course_class_id = cc.id " +
                "JOIN courses c ON cc.course_id = c.id " +
                "WHERE g.student_id = ? " +
                "ORDER BY cc.semester DESC, c.code ASC";

        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Grade mapRow(ResultSet rs) throws SQLException {
        Grade g = new Grade();
        g.setId(rs.getLong("id"));
        g.setCourseClassId(rs.getLong("course_class_id"));
        g.setStudentId(rs.getLong("student_id"));

        // Handle potentially null scores
        g.setAttendanceScore(getObjectDouble(rs, "attendance_score"));
        g.setMidtermScore(getObjectDouble(rs, "midterm_score"));
        g.setFinalScore(getObjectDouble(rs, "final_score"));
        g.setOtherScore(getObjectDouble(rs, "other_score"));
        g.setTotalScore(getObjectDouble(rs, "total_score"));
        g.setGpa(getObjectDouble(rs, "gpa"));

        g.setLetterGrade(rs.getString("letter_grade"));
        g.setStatus(rs.getString("status"));
        g.setNote(rs.getString("note"));

        g.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        g.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);

        g.setStudentName(rs.getString("full_name"));
        g.setStudentCode(rs.getString("student_code"));

        // Optional: Check if columns exist (using metadata or try/catch) strictly
        // speaking,
        // but since we control the query, we can check based on context.
        // Simplest strategy: Try to get them, ignore if not present (which happens for
        // getGradesByClassId if query not updated).
        // However, getGradesByClassId does NOT join courses yet. Let's assume we invoke
        // this from getGradesByStudentId primarily for now.
        // For safety, let's wrap in try-catch or check query context.
        // Or better: Update getGradesByClassId too to keep consistency!
        try {
            g.setCourseName(rs.getString("course_name"));
            g.setCourseCode(rs.getString("course_code"));
            g.setCredits(rs.getInt("credits"));
        } catch (SQLException e) {
            // Columns might not exist in other queries using this mapper
        }
        return g;
    }

    // Helper to read nullable Double
    private Double getObjectDouble(ResultSet rs, String colName) throws SQLException {
        double val = rs.getDouble(colName);
        if (rs.wasNull())
            return null;
        return val;
    }

    public void saveGrade(Grade g) {
        // Upsert based on class_id and student_id
        String checkSql = "SELECT id FROM grades WHERE course_class_id = ? AND student_id = ?";
        long existingId = -1;
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setLong(1, g.getCourseClassId());
            ps.setLong(2, g.getStudentId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    existingId = rs.getLong("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (existingId != -1) {
            // Update
            String updateSql = "UPDATE grades SET attendance_score = ?, midterm_score = ?, final_score = ?, " +
                    "total_score = ?, gpa = ?, letter_grade = ?, status = ?, updated_at = ? WHERE id = ?";
            try (Connection conn = DBContext.getConnection();
                    PreparedStatement ps = conn.prepareStatement(updateSql)) {
                setDoubleOrNull(ps, 1, g.getAttendanceScore());
                setDoubleOrNull(ps, 2, g.getMidtermScore());
                setDoubleOrNull(ps, 3, g.getFinalScore());
                setDoubleOrNull(ps, 4, g.getTotalScore());
                setDoubleOrNull(ps, 5, g.getGpa());
                ps.setString(6, g.getLetterGrade());
                ps.setString(7, g.getStatus());
                ps.setTimestamp(8, Timestamp.valueOf(java.time.LocalDateTime.now()));
                ps.setLong(9, existingId);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            // Insert
            String insertSql = "INSERT INTO grades (course_class_id, student_id, attendance_score, midterm_score, final_score, "
                    +
                    "total_score, gpa, letter_grade, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBContext.getConnection();
                    PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setLong(1, g.getCourseClassId());
                ps.setLong(2, g.getStudentId());
                setDoubleOrNull(ps, 3, g.getAttendanceScore());
                setDoubleOrNull(ps, 4, g.getMidtermScore());
                setDoubleOrNull(ps, 5, g.getFinalScore());
                setDoubleOrNull(ps, 6, g.getTotalScore());
                setDoubleOrNull(ps, 7, g.getGpa());
                ps.setString(8, g.getLetterGrade());
                ps.setString(9, g.getStatus());
                ps.setTimestamp(10, Timestamp.valueOf(java.time.LocalDateTime.now()));
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void setDoubleOrNull(PreparedStatement ps, int index, Double val) throws SQLException {
        if (val == null) {
            ps.setNull(index, Types.FLOAT);
        } else {
            ps.setDouble(index, val);
        }
    }
}
