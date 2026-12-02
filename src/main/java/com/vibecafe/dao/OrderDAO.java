package com.vibecafe.dao;

import com.vibecafe.model.Order;
import com.vibecafe.model.OrderItem;
import com.vibecafe.model.OrderStatusHistory;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    // =========================
    // 1. THỐNG KÊ
    // =========================
    public int countOrders() throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE status = ?";

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    public double getRevenue() throws SQLException {

        String sql = """
            SELECT ISNULL(SUM(total_amount), 0)
            FROM orders
            WHERE status = 'COMPLETED'
            """;

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
        }

        return 0;
    }

    // =========================
    // 2. DANH SÁCH ĐƠN HÀNG
    // =========================
    public List<Order> getOrders(
            String keyword,
            String status,
            int page,
            int pageSize) throws SQLException {

        List<Order> list = new ArrayList<>();

        String sql = """
            SELECT
                o.id,
                o.user_id,
                o.order_code,
                o.recipient_name,
                o.phone,
                o.shipping_address,
                o.subtotal,
                o.discount_amount,
                o.shipping_fee,
                o.total_amount,
                o.payment_method,
                o.payment_status,
                o.status,
                o.customer_note,
                o.admin_note,
                o.created_at,
                o.updated_at,
                u.email AS customer_email
            FROM orders o
            LEFT JOIN users u ON o.user_id = u.id
            WHERE
                (
                    ? = ''
                    OR o.order_code LIKE ?
                    OR o.recipient_name LIKE ?
                    OR o.phone LIKE ?
                    OR u.email LIKE ?
                )
                AND (? = '' OR o.status = ?)
            ORDER BY o.created_at DESC, o.id DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        int offset = (page - 1) * pageSize;

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            String search = keyword == null ? "" : keyword.trim();
            String pattern = "%" + search + "%";
            String filterStatus = status == null ? "" : status.trim();

            ps.setString(1, search);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, pattern);
            ps.setString(6, filterStatus);
            ps.setString(7, filterStatus);
            ps.setInt(8, offset);
            ps.setInt(9, pageSize);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapOrder(rs));
                }
            }
        }

        return list;
    }

    public int countFiltered(String keyword, String status)
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM orders o
            LEFT JOIN users u ON o.user_id = u.id
            WHERE
                (
                    ? = ''
                    OR o.order_code LIKE ?
                    OR o.recipient_name LIKE ?
                    OR o.phone LIKE ?
                    OR u.email LIKE ?
                )
                AND (? = '' OR o.status = ?)
            """;

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            String search = keyword == null ? "" : keyword.trim();
            String pattern = "%" + search + "%";
            String filterStatus = status == null ? "" : status.trim();

            ps.setString(1, search);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, pattern);
            ps.setString(6, filterStatus);
            ps.setString(7, filterStatus);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // =========================
    // 3. CHI TIẾT ĐƠN HÀNG
    // =========================
    public Order getOrderById(int id) throws SQLException {

        String sql = """
            SELECT
                o.*,
                u.email AS customer_email
            FROM orders o
            LEFT JOIN users u ON o.user_id = u.id
            WHERE o.id = ?
            """;

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Order order = mapOrder(rs);

                    order.setItems(getOrderItems(con, id));
                    order.setHistories(getOrderHistory(con, id));

                    return order;
                }
            }
        }

        return null;
    }

    private List<OrderItem> getOrderItems(
            Connection con, int orderId) throws SQLException {

        List<OrderItem> list = new ArrayList<>();

        String sql = """
            SELECT
                id,
                order_id,
                variant_id,
                product_name,
                variant_name,
                sku,
                unit_price,
                quantity,
                subtotal
            FROM order_items
            WHERE order_id = ?
            ORDER BY id
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    OrderItem item = new OrderItem();

                    item.setId(rs.getInt("id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setVariantId(rs.getInt("variant_id"));

                    item.setProductName(
                            rs.getString("product_name")
                    );

                    item.setVariantName(
                            rs.getString("variant_name")
                    );

                    item.setSku(rs.getString("sku"));

                    item.setUnitPrice(
                            rs.getDouble("unit_price")
                    );

                    item.setQuantity(
                            rs.getInt("quantity")
                    );

                    item.setSubtotal(
                            rs.getDouble("subtotal")
                    );

                    list.add(item);
                }
            }
        }

        return list;
    }

    // =========================
    // 4. LỊCH SỬ
    // =========================
    private List<OrderStatusHistory> getOrderHistory(
            Connection con, int orderId) throws SQLException {

        List<OrderStatusHistory> list = new ArrayList<>();

        String sql = """
            SELECT
                h.id,
                h.order_id,
                h.old_status,
                h.new_status,
                h.note,
                h.changed_by,
                h.created_at,
                u.full_name AS changed_by_name
            FROM order_status_history h
            LEFT JOIN users u ON h.changed_by = u.id
            WHERE h.order_id = ?
            ORDER BY h.created_at DESC, h.id DESC
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    OrderStatusHistory history
                            = new OrderStatusHistory();

                    history.setId(rs.getInt("id"));
                    history.setOrderId(
                            rs.getInt("order_id")
                    );

                    history.setOldStatus(
                            rs.getString("old_status")
                    );

                    history.setNewStatus(
                            rs.getString("new_status")
                    );

                    history.setNote(rs.getString("note"));

                    history.setChangedBy(
                            rs.getInt("changed_by")
                    );

                    history.setChangedByName(
                            rs.getString("changed_by_name")
                    );

                    history.setCreatedAt(
                            rs.getTimestamp("created_at")
                    );

                    list.add(history);
                }
            }
        }

        return list;
    }

    // =========================
    // 5. CẬP NHẬT TRẠNG THÁI
    // =========================
    public boolean updateStatus(
            int orderId,
            String newStatus,
            String note,
            int adminId) throws SQLException {

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String oldStatus;

            // Lock order row to prevent concurrent transitions.
            String lockSql = """
                SELECT status
                FROM orders WITH (UPDLOCK, HOLDLOCK)
                WHERE id = ?
                """;

            try (PreparedStatement ps
                    = con.prepareStatement(lockSql)) {

                ps.setInt(1, orderId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }

                    oldStatus = rs.getString("status");
                }
            }

            if (!isValidTransition(oldStatus, newStatus)) {
                con.rollback();
                return false;
            }

            // Update order
            String updateSql = """
                UPDATE orders
                SET status = ?,
                    admin_note = ?,
                    updated_at = GETDATE()
                WHERE id = ?
                """;

            try (PreparedStatement ps
                    = con.prepareStatement(updateSql)) {

                ps.setString(1, newStatus);
                ps.setString(2, note);
                ps.setInt(3, orderId);

                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }
            }

            // Record history
            String historySql = """
                INSERT INTO order_status_history
                (
                    order_id,
                    old_status,
                    new_status,
                    note,
                    changed_by,
                    created_at
                )
                VALUES (?, ?, ?, ?, ?, GETDATE())
                """;

            try (PreparedStatement ps
                    = con.prepareStatement(historySql)) {

                ps.setInt(1, orderId);
                ps.setString(2, oldStatus);
                ps.setString(3, newStatus);
                ps.setString(4, note);
                ps.setInt(5, adminId);

                ps.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException e) {

            if (con != null) {
                con.rollback();
            }

            throw e;

        } finally {

            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    private boolean isValidTransition(
            String oldStatus, String newStatus) {

        if (oldStatus == null || newStatus == null) {
            return false;
        }

        switch (oldStatus) {

            case "PENDING":
                return newStatus.equals("CONFIRMED")
                        || newStatus.equals("CANCELLED");

            case "CONFIRMED":
                return newStatus.equals("PROCESSING")
                        || newStatus.equals("CANCELLED");

            case "PROCESSING":
                return newStatus.equals("SHIPPING")
                        || newStatus.equals("CANCELLED");

            case "SHIPPING":
                return newStatus.equals("COMPLETED");

            default:
                return false;
        }
    }

    // =========================
    // 6. MAP RESULT SET
    // =========================
    private Order mapOrder(ResultSet rs) throws SQLException {

        Order order = new Order();

        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));

        order.setOrderCode(
                rs.getString("order_code")
        );

        order.setRecipientName(
                rs.getString("recipient_name")
        );

        order.setPhone(rs.getString("phone"));

        order.setShippingAddress(
                rs.getString("shipping_address")
        );

        order.setSubtotal(
                rs.getDouble("subtotal")
        );

        order.setDiscountAmount(
                rs.getDouble("discount_amount")
        );

        order.setShippingFee(
                rs.getDouble("shipping_fee")
        );

        order.setTotalAmount(
                rs.getDouble("total_amount")
        );

        order.setPaymentMethod(
                rs.getString("payment_method")
        );

        order.setPaymentStatus(
                rs.getString("payment_status")
        );

        order.setStatus(rs.getString("status"));

        order.setCustomerNote(
                rs.getString("customer_note")
        );

        order.setAdminNote(
                rs.getString("admin_note")
        );

        order.setCreatedAt(
                rs.getTimestamp("created_at")
        );

        order.setUpdatedAt(
                rs.getTimestamp("updated_at")
        );

        order.setCustomerEmail(
                rs.getString("customer_email")
        );

        return order;
    }
}
