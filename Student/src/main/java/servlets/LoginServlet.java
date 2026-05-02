package servlets;

import java.io.IOException;

import dao.StudentDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import models.Student;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String email    = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            // FIX: Relative path "../" ki jagah context-relative path use karo
            resp.sendRedirect(req.getContextPath() + "/frontend/html/login.html?error=empty");
            return;
        }

        Student student = studentDAO.login(email.trim(), password.trim());

        if (student != null) {
            // FIX: Purani session invalidate karo pehle (session fixation attack se bachao)
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = req.getSession(true);
            session.setAttribute("student", student);
            session.setAttribute("studentId", student.getId());
            session.setAttribute("studentName", student.getName());

            resp.sendRedirect(req.getContextPath() + "/frontend/html/dashboard.html");
        } else {
            resp.sendRedirect(req.getContextPath() + "/frontend/html/login.html?error=invalid");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/frontend/html/login.html");
    }
}