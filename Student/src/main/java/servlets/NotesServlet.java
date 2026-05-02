package servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import dao.NoteDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import models.Note;

@WebServlet("/notes")
public class NotesServlet extends HttpServlet {

    private NoteDAO noteDAO = new NoteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            out.print("[]");
            return;
        }

        int studentId = (int) session.getAttribute("studentId");
        List<Note> notes = noteDAO.getNotesByStudent(studentId);

        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < notes.size(); i++) {
            Note n = notes.get(i);
            if (i > 0) json.append(",");
            json.append("{")
                .append("\"id\":").append(n.getId()).append(",")
                .append("\"title\":\"").append(escapeJson(n.getTitle())).append("\",")
                .append("\"content\":\"").append(escapeJson(n.getContent())).append("\",")
                .append("\"subject\":\"").append(escapeJson(n.getSubject())).append("\",")
                .append("\"createdAt\":\"").append(n.getCreatedAt()).append("\"")
                .append("}");
        }
        json.append("]");
        out.print(json.toString());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            out.print("{\"success\": false}");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        int studentId = (int) session.getAttribute("studentId");
        String action  = req.getParameter("action");

        if ("delete".equals(action)) {
            int noteId = Integer.parseInt(req.getParameter("noteId"));
            boolean ok = noteDAO.deleteNote(noteId, studentId);
            out.print("{\"success\": " + ok + "}");
        } else {
            String title   = req.getParameter("title");
            String content = req.getParameter("content");
            String subject = req.getParameter("subject");
            boolean ok = noteDAO.addNote(studentId, title, content, subject);
            out.print("{\"success\": " + ok + "}");
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }
}
