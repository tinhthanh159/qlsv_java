<%@ page import="org.mindrot.jbcrypt.BCrypt" %>
<%
    String pwd = request.getParameter("pwd");
    if (pwd == null) pwd = "password";
    String hash = BCrypt.hashpw(pwd, BCrypt.gensalt());
    out.print(hash);
%>
