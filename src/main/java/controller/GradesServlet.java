package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import model.Grade;
import model.Student;
import model.User;

/*
 * @WebServlet(name = "GradesServlet", urlPatterns = { "/grades" })
 * public class GradesServlet extends HttpServlet {
 * // This servlet is deprecated and merged into GradeServlet.java
 * // Commented out to resolve "Multiple servlets map to path /grades" error.
 * }
 */
