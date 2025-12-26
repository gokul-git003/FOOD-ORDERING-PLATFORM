package dishy;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

interface OrderService {
    void addOrder(String username, String itemName, int price) throws SQLException;
    List<String[]> getUserOrders(String username) throws SQLException;
    int getTotalAmount(String username) throws SQLException;
    List<String[]> getOrdersByDateRange(String username, String fromDate, String toDate) throws SQLException;
    int getTotalAmountByDateRange(String username, String fromDate, String toDate) throws SQLException;
}

public class OrderDAO implements OrderService {

    public void addOrder(String username, String itemName, int price) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Database connection failed");
            }

            String sql = "INSERT INTO orders1 (username, item_name, price, order_date) VALUES (?, ?, ?, NOW())";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, itemName);
                pstmt.setInt(3, price);
                pstmt.executeUpdate();
            }
        }
    }

    public List<String[]> getUserOrders(String username) throws SQLException {
        List<String[]> orders = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Database connection failed");
            }

            String sql = "SELECT item_name, price, order_date FROM orders1 WHERE username = ? ORDER BY order_date DESC";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    String item = rs.getString("item_name");
                    String price = "₹" + rs.getInt("price");
                    String orderDate = rs.getTimestamp("order_date").toString();
                    orders.add(new String[]{item, price, orderDate});
                }
            }
        }
        return orders;
    }

    public int getTotalAmount(String username) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Database connection failed");
            }

            String sql = "SELECT SUM(price) as total FROM orders1 WHERE username = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }

    public List<String[]> getOrdersByDateRange(String username, String fromDate, String toDate) throws SQLException {
        List<String[]> orders = new ArrayList<>();
        String sql = "SELECT item_name, price, order_date FROM orders1 WHERE username = ? AND DATE(order_date) BETWEEN ? AND ? ORDER BY order_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, fromDate);
            pstmt.setString(3, toDate);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String item = rs.getString("item_name");
                String price = "₹" + rs.getInt("price");
                String orderDate = rs.getTimestamp("order_date").toString();
                orders.add(new String[]{item, price, orderDate});
            }
        }
        return orders;
    }

    public int getTotalAmountByDateRange(String username, String fromDate, String toDate) throws SQLException {
        String sql = "SELECT SUM(price) as total FROM orders1 WHERE username = ? AND DATE(order_date) BETWEEN ? AND ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, fromDate);
            pstmt.setString(3, toDate);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }
}