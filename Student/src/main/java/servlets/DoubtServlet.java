package servlets;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.GeminiHelper;

@WebServlet("/doubt")
public class DoubtServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        // session check
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            out.print("{\"error\": \"Please login first\"}");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        String question = req.getParameter("question");
        String subject  = req.getParameter("subject");

        if (question == null || question.trim().isEmpty()) {
            out.print("{\"error\": \"Question empty hai\"}");
            return;
        }

        // subject context add karo question mein
        String fullQuestion = question.trim();
        if (subject != null && !subject.trim().isEmpty()) {
            fullQuestion = "[Subject: " + subject.trim() + "] " + fullQuestion;
        }

        // Gemini se answer lao
        String answer = GeminiHelper.askGemini(fullQuestion);

        // JSON response
        String jsonAnswer = answer.replace("\\", "\\\\")
                                  .replace("\"", "\\\"")
                                  .replace("\n", "\\n")
                                  .replace("\r", "\\r");

        out.print("{\"answer\": \"" + jsonAnswer + "\"}");
    }
}
