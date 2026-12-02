package com.vibecafe.dao;

import com.vibecafe.model.Payment;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    // ==============================
    // LIST
    // ==============================
    public List<Payment> getPage(
            String keyword,
            String status,
            int page,
            int pageSize) throws SQLException {

        List<Payment> list = new ArrayList<>();

        String sql = """
            SELECT
                p.id,
                p.order_id,
                o.order_code,
                o.recipient_name,
                p.payment_method,
                p.amount,
                p.status,
                p.transaction_code,
                p.paid_at,
                p.confirmed_at,
                p.confirmed_by,
                p.note,
                p.created_at,
                u.full_name AS confirmed_by_name
            FROM payments p
            JOIN orders o ON p.order_id = o.id
            LEFT JOIN users u ON p.confirmed_by = u.id
            WHERE
                (
                    ? = ''
                    OR o.order_code LIKE ?
                    OR p.transaction_code LIKE ?
                    OR o.recipient_name LIKE ?
                )
                AND (? = '' OR p.status = ?)
            ORDER BY p.created_at DESC, p.id DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        String search = keyword == null ? "" : keyword.trim();
        String pattern = "%" + search + "%";
        String filterStatus = status == null ? "" : status.trim();

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, search);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, filterStatus);
            ps.setString(6, filterStatus);
            ps.setInt(7, (page - 1) * pageSize);
            ps.setInt(8, pageSize);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapPayment(rs));
                }
            }
        }

        return list;
    }

    public int countFiltered(
            String keyword,
            String status) throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM payments p
            JOIN orders o ON p.order_id = o.id
            WHERE
                (
                    ? = ''
                    OR o.order_code LIKE ?
                    OR p.transaction_code LIKE ?
                    OR o.recipient_name LIKE ?
                )
                AND (? = '' OR p.status = ?)
            """;

        String search = keyword == null ? "" : keyword.trim();
        String pattern = "%" + search + "%";
        String filterStatus = status == null ? "" : status.trim();

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, search);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, filterStatus);
            ps.setString(6, filterStatus);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    public int countByStatus(String status)
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM payments
            WHERE status = ?
            """;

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

    // ==============================
    // DETAIL
    // ==============================
    public Payment getById(int id) throws SQLException {

        String sql = """
            SELECT
                p.id,
                p.order_id,
                o.order_code,
                o.recipient_name,
                p.payment_method,
                p.amount,
                p.status,
                p.transaction_code,
                p.paid_at,
                p.confirmed_at,
                p.confirmed_by,
                p.note,
                p.created_at,
                u.full_name AS confirmed_by_name
            FROM payments p
            JOIN orders o ON p.order_id = o.id
            LEFT JOIN users u ON p.confirmed_by = u.id
            WHERE p.id = ?
            """;

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapPayment(rs);
                }
            }
        }

        return null;
    }

    // ==============================
    // CONFIRM PAYMENT
    // ==============================
    public boolean confirmPayment(
            int paymentId,
            int adminId,
            String note) throws SQLException {

        Connection con = null;

        try {

            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            int orderId;
            String status;
            String paymentMethod;

            String lockSql = """
                SELECT order_id, status, payment_method
                FROM payments WITH (UPDLOCK, HOLDLOCK)
                WHERE id = ?
                """;

            try (PreparedStatement ps
                    = con.prepareStatement(lockSql)) {

                ps.setInt(1, paymentId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }

                    orderId = rs.getInt("order_id");
                    status = rs.getString("status");
                    paymentMethod = rs.getString("payment_method");
                }
            }

            if (!"PENDING".equals(status)) {
                con.rollback();
                return false;
            }

            // Only confirm payment when payment has been verified.
            // COD must not be confirmed before collection.
            String updateSql = """
                UPDATE payments
                SET status = 'PAID',
                    paid_at = GETDATE(),
                    confirmed_at = GETDATE(),
                    confirmed_by = ?,
                    note = ?
                WHERE id = ?
                  AND status = 'PENDING'
                """;

            try (PreparedStatement ps
                    = con.prepareStatement(updateSql)) {

                ps.setInt(1, adminId);
                ps.setString(2, note);
                ps.setInt(3, paymentId);

                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }
            }

            // Update order payment status.
            String orderSql = """
                UPDATE orders
                SET payment_status = 'PAID',
                    updated_at = GETDATE()
                WHERE id = ?
                """;

            try (PreparedStatement ps
                    = con.prepareStatement(orderSql)) {

                ps.setInt(1, orderId);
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

    // ==============================
    // MAP
    // ==============================
    private Payment mapPayment(ResultSet rs)
            throws SQLException {

        Payment p = new Payment();

        p.setId(rs.getInt("id"));
        p.setOrderId(rs.getInt("order_id"));

        p.setOrderCode(
                rs.getString("order_code")
        );

        p.setRecipientName(
                rs.getString("recipient_name")
        );

        p.setPaymentMethod(
                rs.getString("payment_method")
        );

        p.setAmount(rs.getBigDecimal("amount"));

        p.setStatus(rs.getString("status"));

        p.setTransactionCode(
                rs.getString("transaction_code")
        );

        p.setPaidAt(rs.getTimestamp("paid_at"));

        p.setConfirmedAt(
                rs.getTimestamp("confirmed_at")
        );

        int confirmedBy = rs.getInt("confirmed_by");

        if (!rs.wasNull()) {
            p.setConfirmedBy(confirmedBy);
        }

        p.setConfirmedByName(
                rs.getString("confirmed_by_name")
        );

        p.setNote(rs.getString("note"));

        p.setCreatedAt(
                rs.getTimestamp("created_at")
        );

        return p;
    }
}
