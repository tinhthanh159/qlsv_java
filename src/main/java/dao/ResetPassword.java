package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import org.mindrot.jbcrypt.BCrypt;

public class ResetPassword {
    public static void main(String[] args) {
        String username = "admin";
        String newPassword = "123";
        String hash = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));

        String sql = "UPDATE users SET password = ? WHERE username = ?";

        try (Connection conn = DBContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, hash);
            ps.setString(2, username);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("SUCCESS: Password for '" + username + "' has been reset to '" + newPassword + "'");
            } else {
                System.out.println("FAILURE: User '" + username + "' not found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
