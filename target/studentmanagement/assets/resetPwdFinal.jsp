<%@ page import="java.sql.*" %>
<%@ page import="dao.DBContext" %>
<%@ page import="org.mindrot.jbcrypt.BCrypt" %>
<%
    Connection conn = null;
    PreparedStatement ps = null;
    try {
        conn = DBContext.getConnection();
        // Hash for "123"
        String hashedPassword = BCrypt.hashpw("123", BCrypt.gensalt()); 
        
        // Update Admin, Lecturer, Student
        String sql = "UPDATE users SET password = ? WHERE username IN ('admin', 'GV001', 'SV001')";
        ps = conn.prepareStatement(sql);
        ps.setString(1, hashedPassword);
        
        int rows = ps.executeUpdate();
        
        if (rows > 0) {
%>
            <div style="color: green; font-family: monospace; padding: 20px;">
                <h3>âœ… Success!</h3>
                <p>Updated passwords for <strong><%= rows %></strong> users to: <code>123</code></p>
                <p>Affected users (if they exist): admin, GV001, SV001</p>
                <a href="${pageContext.request.contextPath}/login">Go to Login</a>
            </div>
<%
        } else {
%>
            <div style="color: red; font-family: monospace; padding: 20px;">
                <h3>âš ï¸ No users found</h3>
                <p>Could not find users with username: 'admin', 'GV001', or 'SV001'.</p>
                <p>Please check your database.</p>
            </div>
<%
        }
    } catch (Exception e) {
%>
        <div style="color: red; font-family: monospace; padding: 20px;">
            <h3>âŒ Error</h3>
            <pre><%= e.getMessage() %></pre>
        </div>
<%
        e.printStackTrace(new java.io.PrintWriter(out));
    } finally {
        if (ps != null) ps.close();
        if (conn != null) conn.close();
    }
%>
