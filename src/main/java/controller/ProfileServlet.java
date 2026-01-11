package controller;

import dao.StudentDAO;
import dao.UserDAO;
import model.Student;
import model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

@WebServlet(name = "ProfileServlet", urlPatterns = { "/profile", "/profile/update-avatar", "/profile/change-password" })
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 1, // 1 MB
        maxFileSize = 1024 * 1024 * 5, // 5 MB
        maxRequestSize = 1024 * 1024 * 10 // 10 MB
)
public class ProfileServlet extends HttpServlet {
    private StudentDAO studentDAO = new StudentDAO();
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Fetch Student Details if User is a Student
        if ("student".equalsIgnoreCase(user.getRole())) {
            Student student = studentDAO.getStudentByUserId(user.getId());
            if (student == null && user.getEmail() != null) {
                student = studentDAO.getStudentByEmail(user.getEmail());
            }
            request.setAttribute("studentById", student);
        }

        request.getRequestDispatcher("/profile/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getServletPath();
        User user = (User) request.getSession().getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if ("/profile/change-password".equals(action)) {
            handleChangePassword(request, response, user);
        } else if ("/profile/update-avatar".equals(action)) {
            handleUpdateAvatar(request, response, user);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleChangePassword(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        String currentPass = request.getParameter("current_password");
        String newPass = request.getParameter("password");
        String confirmPass = request.getParameter("password_confirmation");

        User authenticatedUser = userDAO.authenticate(user.getUsername(), currentPass);

        if (authenticatedUser == null) {
            request.getSession().setAttribute("error", "Mật khẩu hiện tại không đúng!");
        } else if (newPass == null || !newPass.equals(confirmPass)) {
            request.getSession().setAttribute("error", "Mật khẩu mới không khớp!");
        } else if (newPass.length() < 6) {
            request.getSession().setAttribute("error", "Mật khẩu phải có ít nhất 6 ký tự!");
        } else {
            boolean success = userDAO.changePassword(user.getId(), newPass);
            if (success) {
                request.getSession().setAttribute("success", "Đổi mật khẩu thành công!");
            } else {
                request.getSession().setAttribute("error", "Đổi mật khẩu thất bại, vui lòng thử lại.");
            }
        }
        response.sendRedirect(request.getContextPath() + "/profile");
    }

    private void handleUpdateAvatar(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException, ServletException {
        // Only for students currently, as per requirement logic
        if (!"student".equalsIgnoreCase(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        try {
            Part filePart = request.getPart("avatar");
            if (filePart != null && filePart.getSize() > 0) {
                String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
                String fileExt = fileName.substring(fileName.lastIndexOf(".") + 1);

                // Construct new filename: user_{id}_timestamp.ext
                String newFileName = "user_" + user.getId() + "_" + System.currentTimeMillis() + "." + fileExt;

                // Upload path: webapp/assets/uploads/avatars
                String uploadDir = request.getServletContext().getRealPath("/assets/uploads/avatars");
                File uploadDirFile = new File(uploadDir);
                if (!uploadDirFile.exists()) {
                    uploadDirFile.mkdirs();
                }

                filePart.write(uploadDir + File.separator + newFileName);

                // Update DB
                String dbPath = "assets/uploads/avatars/" + newFileName;
                Student student = studentDAO.getStudentByUserId(user.getId());
                if (student != null) {
                    studentDAO.updateAvatar(student.getId(), dbPath);
                    request.getSession().setAttribute("success", "Cập nhật ảnh đại diện thành công!");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.getSession().setAttribute("error", "Lỗi tải lên ảnh: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/profile");
    }
}
