package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.Note;
import utils.DBConnection;

public class NoteDAO {

    public List<Note> getNotesByStudent(int studentId) {
        List<Note> list = new ArrayList<>();
        String sql = "SELECT * FROM notes WHERE student_id = ? ORDER BY created_at DESC";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Note n = new Note();
                n.setId(rs.getInt("id"));
                n.setStudentId(rs.getInt("student_id"));
                n.setTitle(rs.getString("title"));
                n.setContent(rs.getString("content"));
                n.setSubject(rs.getString("subject"));
                // FIX: created_at ko string ki jagah Timestamp se lena better hai
                // lekin compatibility ke liye String rakha hai
                n.setCreatedAt(rs.getString("created_at"));
                list.add(n);
            }
        } catch (SQLException e) {
            System.out.println("Get notes error: " + e.getMessage());
        }
        return list;
    }

    public boolean addNote(int studentId, String title, String content, String subject) {
        // FIX: Null/empty title aur content check karo
        if (title == null || title.trim().isEmpty()) return false;
        if (content == null || content.trim().isEmpty()) return false;

        String sql = "INSERT INTO notes (student_id, title, content, subject) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setString(2, title.trim());
            ps.setString(3, content.trim());
            ps.setString(4, subject != null ? subject.trim() : "General");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Add note error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteNote(int noteId, int studentId) {
        String sql = "DELETE FROM notes WHERE id = ? AND student_id = ?";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, noteId);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Delete note error: " + e.getMessage());
            return false;
        }
    }
}