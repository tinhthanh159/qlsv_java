<%@ page import="dao.DBContext" %>
<%@ page import="java.sql.*" %>
<%@ page import="org.mindrot.jbcrypt.BCrypt" %>
<%@ page contentType="text/plain;charset=UTF-8" language="java" %>
<%
    String username = "admin";
    String newPassword = "123";
    try {
        String hash = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
        String sql = "UPDATE users SET password = ? WHERE username = ?";
        
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, hash);
            ps.setString(2, username);
            
            int rows = ps.executeUpdate();
            if (rows > 0) {
                out.println("SUCCESS: Password for '" + username + "' has been reset to '" + newPassword + "'");
            } else {
                out.println("FAILURE: User '" + username + "' not found!");
            }
        }
    } catch (Exception e) {
        out.println("EXCEPTION: " + e.getMessage());
        e.printStackTrace(new java.io.PrintWriter(out));
    }
%>
