package dishy;

import java.sql.*;

interface UserService {
    boolean signup(String username, String password) throws SQLException;
    boolean login(String username, String password) throws SQLException;
}

public class UserDAO implements UserService {

    public boolean signup(String username, String password) throws SQLException {
        if (userExists(username)) {
            throw new SQLException("Username already exists");
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Database connection failed");
            }

            String sql = "INSERT INTO users1 (username, password) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                return pstmt.executeUpdate() > 0;
            }
        }
    }

    public boolean login(String username, String password) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Database connection failed");
            }

            String sql = "SELECT * FROM users1 WHERE username = ? AND password = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                ResultSet rs = pstmt.executeQuery();
                return rs.next();
            }
        }
    }

    private boolean userExists(String username) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Database connection failed");
            }

            String sql = "SELECT id FROM users1 WHERE username = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                ResultSet rs = pstmt.executeQuery();
                return rs.next();
            }
        }
    }
}