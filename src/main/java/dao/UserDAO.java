package dao;

import model.User;
import java.sql.*;
import org.mindrot.jbcrypt.BCrypt;

public class UserDAO {

    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE (username = ? OR email = ?) AND is_active = 1 AND deleted_at IS NULL";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (storedHash != null && storedHash.startsWith("$2y$")) {
                        storedHash = storedHash.replaceFirst("\\$2y\\$", "\\$2a\\$");
                    }
                    if (BCrypt.checkpw(password, storedHash)) {
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Xác thực thất bại
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setRole(rs.getString("role"));
        boolean isActive = rs.getBoolean("is_active");
        u.setStatus(isActive ? "active" : "inactive");

        // Xử lý các timestamps có thể null
        if (rs.getTimestamp("created_at") != null) {
            u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        if (rs.getTimestamp("updated_at") != null) {
            u.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        if (rs.getTimestamp("deleted_at") != null) {
            u.setDeletedAt(rs.getTimestamp("deleted_at").toLocalDateTime());
        }
        return u;
    }

    // Các phương thức bổ sung cho User CRUD nếu cần (ví dụ: tạo user khi tạo Sinh
    // viên/Giảng viên)
    // Hiện tại, giả định user được tạo riêng hoặc tự động.
    // Tôi nên thêm phương thức createUser để hoàn thiện nếu thực hiện quy trình đầy
    // đủ.
    public boolean changePassword(long userId, String newPassword) {
        String sql = "UPDATE users SET password = ?, updated_at = ? WHERE id = ?";
        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            String hash = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            ps.setString(1, hash);
            ps.setTimestamp(2, Timestamp.valueOf(java.time.LocalDateTime.now()));
            ps.setLong(3, userId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
