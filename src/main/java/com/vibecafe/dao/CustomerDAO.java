package com.vibecafe.dao;

import com.vibecafe.model.Customer;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerDAO {

    // ==============================
    // 1. DANH SÁCH KHÁCH HÀNG
    // ==============================
    public List<Customer> getPage(String keyword, String status,
            int page, int pageSize) {

        List<Customer> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
            SELECT u.id, u.full_name, u.email, u.phone,
                   u.status, u.created_at,
                   ISNULL(o.total_orders, 0) AS total_orders,
                   ISNULL(o.total_spent, 0) AS total_spent
            FROM users u
            INNER JOIN roles r ON u.role_id = r.id
            LEFT JOIN (
                SELECT user_id,
                       COUNT(*) AS total_orders,
                       SUM(total_amount) AS total_spent
                FROM orders
                GROUP BY user_id
            ) o ON u.id = o.user_id
            WHERE UPPER(r.name) = 'CUSTOMER'
            """);

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("""
                AND (
                    u.full_name LIKE ?
                    OR u.email LIKE ?
                    OR u.phone LIKE ?
                )
                """);
        }

        if (status != null && !status.isEmpty()
                && !"ALL".equalsIgnoreCase(status)) {
            sql.append(" AND u.status = ? ");
        }

        sql.append("""
            ORDER BY u.created_at DESC, u.id DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """);

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                String search = "%" + keyword.trim() + "%";
                ps.setString(index++, search);
                ps.setString(index++, search);
                ps.setString(index++, search);
            }

            if (status != null && !status.isEmpty()
                    && !"ALL".equalsIgnoreCase(status)) {
                ps.setString(index++, status);
            }

            ps.setInt(index++, (page - 1) * pageSize);
            ps.setInt(index, pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Customer customer = mapCustomer(rs);

                    customer.setTotalOrders(rs.getInt("total_orders"));
                    customer.setTotalSpent(rs.getDouble("total_spent"));

                    list.add(customer);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // ==============================
    // 2. ĐẾM KHÁCH HÀNG
    // ==============================
    public int countFiltered(String keyword, String status) {

        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(*)
            FROM users u
            INNER JOIN roles r ON u.role_id = r.id
            WHERE UPPER(r.name) = 'CUSTOMER'
            """);

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("""
                AND (
                    u.full_name LIKE ?
                    OR u.email LIKE ?
                    OR u.phone LIKE ?
                )
                """);
        }

        if (status != null && !status.isEmpty()
                && !"ALL".equalsIgnoreCase(status)) {
            sql.append(" AND u.status = ? ");
        }

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                String search = "%" + keyword.trim() + "%";

                ps.setString(index++, search);
                ps.setString(index++, search);
                ps.setString(index++, search);
            }

            if (status != null && !status.isEmpty()
                    && !"ALL".equalsIgnoreCase(status)) {
                ps.setString(index++, status);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // ==============================
    // 3. THỐNG KÊ
    // ==============================
    public int countCustomers() {
        return countByStatus(null);
    }

    public int countActive() {
        return countByStatus("ACTIVE");
    }

    public int countLocked() {
        return countByStatus("LOCKED");
    }

    private int countByStatus(String status) {

        String sql = """
            SELECT COUNT(*)
            FROM users u
            INNER JOIN roles r ON u.role_id = r.id
            WHERE UPPER(r.name) = 'CUSTOMER'
            """;

        if (status != null) {
            sql += " AND u.status = ?";
        }

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            if (status != null) {
                ps.setString(1, status);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // ==============================
    // 4. CHI TIẾT KHÁCH HÀNG
    // ==============================
    public Customer getById(int id) {

        String sql = """
            SELECT u.id, u.full_name, u.email, u.phone,
                   u.status, u.created_at,
                   ISNULL(o.total_orders, 0) AS total_orders,
                   ISNULL(o.total_spent, 0) AS total_spent
            FROM users u
            INNER JOIN roles r ON u.role_id = r.id
            LEFT JOIN (
                SELECT user_id,
                       COUNT(*) AS total_orders,
                       SUM(total_amount) AS total_spent
                FROM orders
                GROUP BY user_id
            ) o ON u.id = o.user_id
            WHERE u.id = ?
              AND UPPER(r.name) = 'CUSTOMER'
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Customer customer = mapCustomer(rs);

                    customer.setTotalOrders(
                            rs.getInt("total_orders")
                    );

                    customer.setTotalSpent(
                            rs.getDouble("total_spent")
                    );

                    return customer;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ==============================
    // 5. LỊCH SỬ ĐƠN HÀNG
    // ==============================
    public List<Map<String, Object>> getOrderHistory(int customerId) {

        List<Map<String, Object>> list = new ArrayList<>();

        String sql = """
            SELECT id, order_code, total_amount,
                   status, created_at
            FROM orders
            WHERE user_id = ?
            ORDER BY created_at DESC, id DESC
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> order = new HashMap<>();

                    order.put("id", rs.getInt("id"));
                    order.put("orderCode", rs.getString("order_code"));
                    order.put("totalAmount", rs.getDouble("total_amount"));
                    order.put("status", rs.getString("status"));
                    order.put("createdAt", rs.getTimestamp("created_at"));

                    list.add(order);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // ==============================
    // 6. KHÓA / MỞ KHÓA TÀI KHOẢN
    // ==============================
    public boolean updateStatus(int customerId, String newStatus) {

        if (!"ACTIVE".equals(newStatus)
                && !"LOCKED".equals(newStatus)) {
            return false;
        }

        String sql = """
            UPDATE users
            SET status = ?, updated_at = GETDATE()
            WHERE id = ?
              AND role_id IN (
                  SELECT id FROM roles
                  WHERE UPPER(name) = 'CUSTOMER'
              )
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, customerId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // ==============================
    // 7. MAP RESULT SET
    // ==============================
    private Customer mapCustomer(ResultSet rs) throws SQLException {

        Customer customer = new Customer();

        customer.setId(rs.getInt("id"));
        customer.setFullName(rs.getString("full_name"));
        customer.setEmail(rs.getString("email"));
        customer.setPhone(rs.getString("phone"));
        customer.setStatus(rs.getString("status"));
        customer.setCreatedAt(rs.getTimestamp("created_at"));

        return customer;
    }
}
