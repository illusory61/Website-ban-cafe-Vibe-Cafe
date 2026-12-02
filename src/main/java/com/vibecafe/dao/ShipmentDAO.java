package com.vibecafe.dao;

import com.vibecafe.model.Shipment;
import com.vibecafe.model.ShipmentHistory;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ShipmentDAO {

    // ==============================
    // LIST
    // ==============================
    public List<Shipment> getPage(
            String keyword,
            String status,
            int page,
            int pageSize) throws SQLException {

        List<Shipment> list = new ArrayList<>();

        String sql = """
            SELECT
                s.id,
                s.order_id,
                o.order_code,
                o.recipient_name,
                o.phone,
                o.shipping_address,
                s.carrier,
                s.tracking_number,
                s.shipping_status,
                s.shipping_fee,
                s.shipped_at,
                s.delivered_at,
                s.shipping_note,
                s.updated_by,
                s.created_at,
                s.updated_at,
                u.full_name AS updated_by_name
            FROM shipments s
            JOIN orders o ON s.order_id = o.id
            LEFT JOIN users u ON s.updated_by = u.id
            WHERE
                (
                    ? = ''
                    OR o.order_code LIKE ?
                    OR o.recipient_name LIKE ?
                    OR o.phone LIKE ?
                    OR s.tracking_number LIKE ?
                )
                AND (? = '' OR s.shipping_status = ?)
            ORDER BY s.updated_at DESC, s.id DESC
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
            ps.setString(5, pattern);
            ps.setString(6, filterStatus);
            ps.setString(7, filterStatus);
            ps.setInt(8, (page - 1) * pageSize);
            ps.setInt(9, pageSize);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapShipment(rs));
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
            FROM shipments s
            JOIN orders o ON s.order_id = o.id
            WHERE
                (
                    ? = ''
                    OR o.order_code LIKE ?
                    OR o.recipient_name LIKE ?
                    OR o.phone LIKE ?
                    OR s.tracking_number LIKE ?
                )
                AND (? = '' OR s.shipping_status = ?)
            """;

        String search = keyword == null ? "" : keyword.trim();
        String pattern = "%" + search + "%";
        String filterStatus = status == null ? "" : status.trim();

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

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

    public int countByStatus(String status)
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM shipments
            WHERE shipping_status = ?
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
    public Shipment getById(int id) throws SQLException {

        String sql = """
            SELECT
                s.id,
                s.order_id,
                o.order_code,
                o.recipient_name,
                o.phone,
                o.shipping_address,
                s.carrier,
                s.tracking_number,
                s.shipping_status,
                s.shipping_fee,
                s.shipped_at,
                s.delivered_at,
                s.shipping_note,
                s.updated_by,
                s.created_at,
                s.updated_at,
                u.full_name AS updated_by_name
            FROM shipments s
            JOIN orders o ON s.order_id = o.id
            LEFT JOIN users u ON s.updated_by = u.id
            WHERE s.id = ?
            """;

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapShipment(rs);
                }
            }
        }

        return null;
    }

    // ==============================
    // CREATE SHIPMENT
    // ==============================
    public boolean createShipment(
            int orderId,
            String carrier,
            String trackingNumber,
            java.math.BigDecimal shippingFee,
            String note,
            int adminId) throws SQLException {

        Connection con = null;

        try {

            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String sql = """
            INSERT INTO shipments (
                order_id,
                carrier,
                tracking_number,
                shipping_status,
                shipping_fee,
                shipping_note,
                updated_by,
                created_at,
                updated_at
            )
            VALUES (
                ?, ?, ?, 'PREPARING', ?, ?, ?, GETDATE(), GETDATE()
            )
            """;

            int shipmentId;

            try (PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, orderId);
                ps.setString(2, carrier);
                ps.setString(3, trackingNumber);
                ps.setBigDecimal(4, shippingFee);
                ps.setString(5, note);
                ps.setInt(6, adminId);

                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }

                    shipmentId = rs.getInt(1);
                }
            }

            String historySql = """
            INSERT INTO shipment_history (
                shipment_id,
                old_status,
                new_status,
                note,
                changed_by,
                created_at
            )
            VALUES (?, NULL, 'PREPARING', ?, ?, GETDATE())
            """;

            try (PreparedStatement ps
                    = con.prepareStatement(historySql)) {

                ps.setInt(1, shipmentId);
                ps.setString(2, note);
                ps.setInt(3, adminId);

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
    // UPDATE INFORMATION
    // ==============================
    public boolean updateInfo(
            int shipmentId,
            String carrier,
            String trackingNumber,
            java.math.BigDecimal shippingFee,
            String note,
            int adminId) throws SQLException {

        String sql = """
            UPDATE shipments
            SET carrier = ?,
                tracking_number = ?,
                shipping_fee = ?,
                shipping_note = ?,
                updated_by = ?,
                updated_at = GETDATE()
            WHERE id = ?
              AND shipping_status NOT IN ('DELIVERED', 'RETURNED')
            """;

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, carrier);
            ps.setString(2, trackingNumber);
            ps.setBigDecimal(3, shippingFee);
            ps.setString(4, note);
            ps.setInt(5, adminId);
            ps.setInt(6, shipmentId);

            return ps.executeUpdate() == 1;
        }
    }

    // ==============================
    // UPDATE STATUS
    // ==============================
    public boolean updateStatus(
            int shipmentId,
            String newStatus,
            String note,
            int adminId) throws SQLException {

        Connection con = null;

        try {

            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String oldStatus;

            String lockSql = """
                SELECT shipping_status
                FROM shipments WITH (UPDLOCK, HOLDLOCK)
                WHERE id = ?
                """;

            try (PreparedStatement ps
                    = con.prepareStatement(lockSql)) {

                ps.setInt(1, shipmentId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }

                    oldStatus = rs.getString("shipping_status");
                }
            }

            if (!isValidTransition(oldStatus, newStatus)) {
                con.rollback();
                return false;
            }

            String updateSql = """
                UPDATE shipments
                SET shipping_status = ?,
                    shipping_note = ?,
                    updated_by = ?,
                    updated_at = GETDATE(),
                    shipped_at = CASE
                        WHEN ? = 'SHIPPED'
                             AND shipped_at IS NULL
                        THEN GETDATE()
                        ELSE shipped_at
                    END,
                    delivered_at = CASE
                        WHEN ? = 'DELIVERED'
                        THEN GETDATE()
                        ELSE delivered_at
                    END
                WHERE id = ?
                """;

            try (PreparedStatement ps
                    = con.prepareStatement(updateSql)) {

                ps.setString(1, newStatus);
                ps.setString(2, note);
                ps.setInt(3, adminId);
                ps.setString(4, newStatus);
                ps.setString(5, newStatus);
                ps.setInt(6, shipmentId);

                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }
            }

            String historySql = """
                INSERT INTO shipment_history (
                    shipment_id,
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

                ps.setInt(1, shipmentId);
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

    // ==============================
    // HISTORY
    // ==============================
    public List<ShipmentHistory> getHistory(
            int shipmentId) throws SQLException {

        List<ShipmentHistory> list = new ArrayList<>();

        String sql = """
            SELECT
                h.id,
                h.shipment_id,
                h.old_status,
                h.new_status,
                h.note,
                h.changed_by,
                h.created_at,
                u.full_name AS changed_by_name
            FROM shipment_history h
            LEFT JOIN users u ON h.changed_by = u.id
            WHERE h.shipment_id = ?
            ORDER BY h.created_at DESC, h.id DESC
            """;

        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, shipmentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    ShipmentHistory h = new ShipmentHistory();

                    h.setId(rs.getInt("id"));
                    h.setShipmentId(
                            rs.getInt("shipment_id")
                    );

                    h.setOldStatus(
                            rs.getString("old_status")
                    );

                    h.setNewStatus(
                            rs.getString("new_status")
                    );

                    h.setNote(rs.getString("note"));

                    int changedBy = rs.getInt("changed_by");

                    if (!rs.wasNull()) {
                        h.setChangedBy(changedBy);
                    }

                    h.setChangedByName(
                            rs.getString("changed_by_name")
                    );

                    h.setCreatedAt(
                            rs.getTimestamp("created_at")
                    );

                    list.add(h);
                }
            }
        }

        return list;
    }

    // ==============================
    // TRANSITIONS
    // ==============================
    private boolean isValidTransition(
            String oldStatus, String newStatus) {

        if (oldStatus == null || newStatus == null) {
            return false;
        }

        switch (oldStatus) {

            case "PREPARING":
                return newStatus.equals("READY");

            case "READY":
                return newStatus.equals("SHIPPED");

            case "SHIPPED":
                return newStatus.equals("IN_TRANSIT")
                        || newStatus.equals("FAILED");

            case "IN_TRANSIT":
                return newStatus.equals("DELIVERED")
                        || newStatus.equals("FAILED");

            case "FAILED":
                return newStatus.equals("READY")
                        || newStatus.equals("RETURNED");

            case "DELIVERED":
                return newStatus.equals("RETURNED");

            default:
                return false;
        }
    }

    // ==============================
    // MAP
    // ==============================
    private Shipment mapShipment(ResultSet rs)
            throws SQLException {

        Shipment s = new Shipment();

        s.setId(rs.getInt("id"));
        s.setOrderId(rs.getInt("order_id"));

        s.setOrderCode(
                rs.getString("order_code")
        );

        s.setRecipientName(
                rs.getString("recipient_name")
        );

        s.setPhone(rs.getString("phone"));

        s.setShippingAddress(
                rs.getString("shipping_address")
        );

        s.setCarrier(rs.getString("carrier"));

        s.setTrackingNumber(
                rs.getString("tracking_number")
        );

        s.setShippingStatus(
                rs.getString("shipping_status")
        );

        s.setShippingFee(
                rs.getBigDecimal("shipping_fee")
        );

        s.setShippedAt(
                rs.getTimestamp("shipped_at")
        );

        s.setDeliveredAt(
                rs.getTimestamp("delivered_at")
        );

        s.setShippingNote(
                rs.getString("shipping_note")
        );

        int updatedBy = rs.getInt("updated_by");

        if (!rs.wasNull()) {
            s.setUpdatedBy(updatedBy);
        }

        s.setUpdatedByName(
                rs.getString("updated_by_name")
        );

        s.setCreatedAt(
                rs.getTimestamp("created_at")
        );

        s.setUpdatedAt(
                rs.getTimestamp("updated_at")
        );

        return s;
    }
}
