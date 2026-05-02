package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// DB connection helper - single place to manage connection
public class DBConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/studentai_db";
    private static final String USER     = "root";
    private static final String PASSWORD = "Vscoder@#9572"; // apna MySQL password yahan dalo

    // FIX: Single static connection ka issue tha - agar connection close ho jata
    // toh poora app crash ho jata tha. Ab har baar fresh check karta hai.
    private static Connection conn = null;

    public static Connection getConnection() throws SQLException {
        try {
            if (conn == null || conn.isClosed() || !conn.isValid(2)) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("DB Connection established.");
            }
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver nahi mila: " + e.getMessage());
            throw new SQLException("Driver not found");
        }
        return conn;
    }

    public static void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                conn = null;
            }
        } catch (SQLException e) {
            System.out.println("Connection close karne mein error: " + e.getMessage());
        }
    }
}