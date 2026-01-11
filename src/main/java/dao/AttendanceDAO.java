package dao;

import model.Attendance;
import model.AttendanceSession;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    // --- SESSIONS ---
    public List<AttendanceSession> getSessionsByClass(long classId) {
        List<AttendanceSession> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance_sessions WHERE course_class_id = ? ORDER BY session_date DESC, start_time DESC";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AttendanceSession as = new AttendanceSession();
                    as.setId(rs.getLong("id"));
                    as.setCourseClassId(rs.getLong("course_class_id"));
                    as.setSessionDate(rs.getDate("session_date").toLocalDate());
                    as.setStartTime(rs.getTime("start_time").toLocalTime());
                    as.setEndTime(rs.getTime("end_time").toLocalTime());
                    as.setQrCodeToken(rs.getString("qr_code_token"));
                    as.setStatus(rs.getString("status"));
                    as.setNote(rs.getString("note"));
                    as.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    list.add(as);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public AttendanceSession getSessionById(long id) {
        String sql = "SELECT * FROM attendance_sessions WHERE id = ?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    AttendanceSession as = new AttendanceSession();
                    as.setId(rs.getLong("id"));
                    as.setCourseClassId(rs.getLong("course_class_id"));
                    as.setSessionDate(rs.getDate("session_date").toLocalDate());
                    as.setStartTime(rs.getTime("start_time").toLocalTime());
                    as.setEndTime(rs.getTime("end_time").toLocalTime());
                    as.setQrCodeToken(rs.getString("qr_code_token"));
                    as.setStatus(rs.getString("status"));
                    as.setNote(rs.getString("note"));
                    return as;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void addSession(AttendanceSession as) {
        String sql = "INSERT INTO attendance_sessions (course_class_id, session_date, start_time, end_time, qr_code_token, status, note, created_at) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, as.getCourseClassId());
            ps.setDate(2, Date.valueOf(as.getSessionDate()));
            ps.setTime(3, Time.valueOf(as.getStartTime()));
            ps.setTime(4, Time.valueOf(as.getEndTime()));
            ps.setString(5, as.getQrCodeToken());
            ps.setString(6, as.getStatus());
            ps.setString(7, as.getNote());
            ps.setTimestamp(8, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateSessionStatus(long id, String status) {
        String sql = "UPDATE attendance_sessions SET status = ? WHERE id = ?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- ATTENDANCES ---
    public List<Attendance> getAttendancesBySession(long sessionId) {
        List<Attendance> list = new ArrayList<>();
        // This query needs to be smart: Get all enrolled students, and left join with
        // attendance records
        // BUT, for now, let's just get existing attendance records.
        // The business logic to merge with enrolled students will be in the DAO or
        // Servlet.
        // Let's assume the calling code wants the raw records.
        String sql = "SELECT a.* FROM attendances a WHERE a.attendance_session_id = ?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Attendance a = new Attendance();
                    a.setId(rs.getLong("id"));
                    a.setCourseClassId(rs.getLong("course_class_id"));
                    a.setStudentId(rs.getLong("student_id"));
                    a.setAttendanceSessionId(rs.getLong("attendance_session_id"));
                    a.setStatus(rs.getString("status"));
                    a.setNote(rs.getString("note"));
                    // Schema does not have check_in_time, skipping
                    // a.setCheckInTime(...)
                    list.add(a);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void saveAttendance(Attendance a) {
        System.out.println("DEBUG: saveAttendance called for Student: " + a.getStudentId() + ", Session: "
                + a.getAttendanceSessionId() + ", Status: " + a.getStatus());

        // Upsert logic: if exists for session+student, update. Else insert.
        // Check existence
        String checkSql = "SELECT id FROM attendances WHERE attendance_session_id = ? AND student_id = ?";
        long existingId = -1;
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setLong(1, a.getAttendanceSessionId());
            ps.setLong(2, a.getStudentId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    existingId = rs.getLong("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (existingId != -1) {
            System.out.println("DEBUG: Updating existing attendance ID: " + existingId);
            // Update
            String updateSql = "UPDATE attendances SET status = ?, note = ?, updated_at = ? WHERE id = ?";
            try (Connection conn = DBContext.getConnection();
                    PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, a.getStatus());
                ps.setString(2, a.getNote());
                ps.setTimestamp(3, Timestamp.valueOf(java.time.LocalDateTime.now()));
                ps.setLong(4, existingId);
                int rows = ps.executeUpdate();
                System.out.println("DEBUG: Update rows affected: " + rows);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("DEBUG: Inserting new attendance record");
            // Insert
            String insertSql = "INSERT INTO attendances (course_class_id, student_id, attendance_session_id, status, note, created_at) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBContext.getConnection();
                    PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setLong(1, a.getCourseClassId());
                ps.setLong(2, a.getStudentId());
                ps.setLong(3, a.getAttendanceSessionId());
                ps.setString(4, a.getStatus());
                ps.setString(5, a.getNote());
                ps.setTimestamp(6, Timestamp.valueOf(java.time.LocalDateTime.now()));
                int rows = ps.executeUpdate();
                System.out.println("DEBUG: Insert rows affected: " + rows);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
