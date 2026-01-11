package filter;

import model.User;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(filterName = "AuthFilter", urlPatterns = { "/*" })
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getServletPath();

        // Allow public resources (CSS, JS, Login)
        if (path.startsWith("/login") || path.startsWith("/assets") || path.startsWith("/css")
                || path.startsWith("/js")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            // Save requested URL for redirect after login
            String queryString = httpRequest.getQueryString();
            String redirectUrl = path + (queryString != null ? "?" + queryString : "");

            // Create session if not exists to save the redirect URL
            session = httpRequest.getSession(true);
            session.setAttribute("redirectUrl", redirectUrl);

            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
        } else {
            String role = user.getRole();
            boolean allowed = false;

            // Admin: Full Access
            if ("admin".equalsIgnoreCase(role)) {
                allowed = true;
            }
            // Lecturer: Dashboard, Courses (View), Classes (View), Attendance, Grades
            else if ("lecturer".equalsIgnoreCase(role)) {
                if (path.equals("/dashboard") || path.equals("/home") || path.equals("/logout") ||
                        path.startsWith("/attendance") || path.startsWith("/grades") ||
                        path.equals("/courses") || path.startsWith("/course-classes") ||
                        path.equals("/api/send-email")) {
                    allowed = true;
                    // Prevent Lecturers from deleting/adding courses if needed, but for now allow
                    // access to the module
                    // Refinement: Block specific destructive actions if URL patterns differ, e.g.
                    // /courses/delete
                    if (path.contains("/delete") && !path.contains("/grades") && !path.contains("/attendance")) {
                        allowed = false; // Simple protection against deleting core data
                    }
                }
            }
            // Student: Dashboard, Enrollments, Grades (View), Attendance (View)
            else if ("student".equalsIgnoreCase(role)) {
                if (path.equals("/dashboard") || path.equals("/home") || path.equals("/logout") ||
                        path.startsWith("/enrollments") ||
                        path.equals("/schedule") || // Allow Schedule Page
                        path.startsWith("/grades") ||
                        path.startsWith("/profile") || // Allow Profile Page
                        path.startsWith("/attendance")) {
                    allowed = true;
                    // Students shouldn't be able to enter grades or check attendance (write),
                    // but often read/write is same URL with POST.
                    // For now, allow the path, rely on Servlet/View logic or further refinement.
                    // Access to /students, /lecturers, /majors etc is BLOCKED.
                }
            }

            if (allowed) {
                chain.doFilter(request, response);
            } else {
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
            }
        }
    }
}
