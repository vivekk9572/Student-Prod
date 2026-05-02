package servlets;

import java.io.IOException;

import dao.StudentDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String name     = req.getParameter("name");
        String email    = req.getParameter("email");
        String password = req.getParameter("password");

        if (name == null || name.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            // FIX: "../" ki jagah getContextPath() use karo
            resp.sendRedirect(req.getContextPath() + "/frontend/html/register.html?error=empty");
            return;
        }

        // FIX: Basic email format check
        if (!email.trim().contains("@") || !email.trim().contains(".")) {
            resp.sendRedirect(req.getContextPath() + "/frontend/html/register.html?error=invalidemail");
            return;
        }

        if (studentDAO.emailExists(email.trim())) {
            resp.sendRedirect(req.getContextPath() + "/frontend/html/register.html?error=exists");
            return;
        }

        boolean success = studentDAO.register(name.trim(), email.trim(), password.trim());

        if (success) {
            resp.sendRedirect(req.getContextPath() + "/frontend/html/login.html?msg=registered");
        } else {
            resp.sendRedirect(req.getContextPath() + "/frontend/html/register.html?error=failed");
        }
    }

    // FIX: doGet add karo - directly /register URL kholey toh register page pe jaye
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/frontend/html/register.html");
    }
}