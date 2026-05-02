package dao;

import models.Todo;
import utils.DBConnection;

import java.sql.*;
import java.util.*;

public class TodoDAO {

    public List<Todo> getTodosByStudent(int studentId) {
        List<Todo> list = new ArrayList<>();
        String sql = "SELECT * FROM todos WHERE student_id = ? ORDER BY is_done ASC, due_date ASC";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Todo t = new Todo();
                t.setId(rs.getInt("id"));
                t.setStudentId(rs.getInt("student_id"));
                t.setTask(rs.getString("task"));
                t.setSubject(rs.getString("subject"));
                t.setDueDate(rs.getString("due_date"));
                t.setDone(rs.getInt("is_done") == 1);
                list.add(t);
            }
        } catch (SQLException e) {
            System.out.println("Get todos error: " + e.getMessage());
        }
        return list;
    }

    public boolean addTodo(int studentId, String task, String subject, String dueDate) {
        // FIX: task null/empty check
        if (task == null || task.trim().isEmpty()) return false;

        String sql = "INSERT INTO todos (student_id, task, subject, due_date) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setString(2, task.trim());
            ps.setString(3, subject != null && !subject.trim().isEmpty() ? subject.trim() : "General");
            // FIX: empty string ki jagah NULL store karo DB mein
            if (dueDate == null || dueDate.trim().isEmpty()) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setString(4, dueDate.trim());
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Add todo error: " + e.getMessage());
            return false;
        }
    }

    public boolean markDone(int todoId, int studentId) {
        String sql = "UPDATE todos SET is_done = 1 WHERE id = ? AND student_id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, todoId);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Mark done error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteTodo(int todoId, int studentId) {
        String sql = "DELETE FROM todos WHERE id = ? AND student_id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, todoId);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Delete todo error: " + e.getMessage());
            return false;
        }
    }
}