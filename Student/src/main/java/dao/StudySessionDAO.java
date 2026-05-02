package dao;

import models.StudySession;
import utils.DBConnection;

import java.sql.*;
import java.util.*;

public class StudySessionDAO {

    public List<StudySession> getSessionsByStudent(int studentId) {
        List<StudySession> list = new ArrayList<>();
        String sql = "SELECT * FROM study_sessions WHERE student_id = ? ORDER BY session_date DESC";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                StudySession ss = new StudySession();
                ss.setId(rs.getInt("id"));
                ss.setStudentId(rs.getInt("student_id"));
                ss.setSubject(rs.getString("subject"));
                ss.setHoursStudied(rs.getDouble("hours_studied"));
                ss.setScore(rs.getInt("score"));
                ss.setSessionDate(rs.getString("session_date"));
                list.add(ss);
            }
        } catch (SQLException e) {
            System.out.println("Get sessions error: " + e.getMessage());
        }
        return list;
    }

    public boolean addSession(int studentId, String subject, double hours, int score, String date) {
        String sql = "INSERT INTO study_sessions (student_id, subject, hours_studied, score, session_date) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setString(2, subject);
            ps.setDouble(3, hours);
            ps.setInt(4, score);
            ps.setString(5, date);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Add session error: " + e.getMessage());
            return false;
        }
    }

    // FIX: Map<String, List<Object>> ki jagah strongly-typed Map use karo
    // PredictServlet mein casting errors aa rahe the (Double/Integer ClassCastException)
    public Map<String, List<Number>> getHoursAndScores(int studentId) {
        Map<String, List<Number>> data = new HashMap<>();
        List<Number> hoursList  = new ArrayList<>();
        List<Number> scoresList = new ArrayList<>();

        String sql = "SELECT hours_studied, score FROM study_sessions WHERE student_id = ? AND score > 0";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                hoursList.add(rs.getDouble("hours_studied"));
                scoresList.add(rs.getInt("score"));
            }
        } catch (SQLException e) {
            System.out.println("Get ML data error: " + e.getMessage());
        }

        data.put("hours", hoursList);
        data.put("scores", scoresList);
        return data;
    }
}