package servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import dao.TodoDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import models.Todo;

@WebServlet("/todos")
public class TodoServlet extends HttpServlet {

    private TodoDAO todoDAO = new TodoDAO();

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
        List<Todo> todos = todoDAO.getTodosByStudent(studentId);

        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < todos.size(); i++) {
            Todo t = todos.get(i);
            if (i > 0) json.append(",");
            json.append("{")
                .append("\"id\":").append(t.getId()).append(",")
                .append("\"task\":\"").append(escapeJson(t.getTask())).append("\",")
                .append("\"subject\":\"").append(escapeJson(t.getSubject())).append("\",")
                .append("\"dueDate\":\"").append(t.getDueDate() != null ? t.getDueDate() : "").append("\",")
                .append("\"isDone\":").append(t.isDone())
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
        String action = req.getParameter("action");

        if ("done".equals(action)) {
            int todoId = Integer.parseInt(req.getParameter("todoId"));
            boolean ok = todoDAO.markDone(todoId, studentId);
            out.print("{\"success\": " + ok + "}");
        } else if ("delete".equals(action)) {
            int todoId = Integer.parseInt(req.getParameter("todoId"));
            boolean ok = todoDAO.deleteTodo(todoId, studentId);
            out.print("{\"success\": " + ok + "}");
        } else {
            String task    = req.getParameter("task");
            String subject = req.getParameter("subject");
            String dueDate = req.getParameter("dueDate");
            boolean ok = todoDAO.addTodo(studentId, task, subject, dueDate != null ? dueDate : "");
            out.print("{\"success\": " + ok + "}");
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }
}
