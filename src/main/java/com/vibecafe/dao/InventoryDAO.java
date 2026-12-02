package com.vibecafe.dao;

import com.vibecafe.model.Inventory;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    private static final String BASE_QUERY = """
        SELECT
            i.id,
            i.variant_id,
            pv.product_id,
            p.name AS product_name,
            pv.name AS variant_name,
            pv.sku,
            i.quantity,
            i.min_stock,
            i.updated_at,
            COALESCE(pi.image_url, p.image_url) AS image_url
        FROM inventories i
        INNER JOIN product_variants pv
            ON i.variant_id = pv.id
        INNER JOIN products p
            ON pv.product_id = p.id
        OUTER APPLY (
            SELECT TOP 1 image_url
            FROM product_images
            WHERE product_id = p.id
              AND is_primary = 1
            ORDER BY id DESC
        ) pi
        """;

    private Inventory mapResult(ResultSet rs)
            throws SQLException {

        Inventory inventory = new Inventory();

        inventory.setId(rs.getInt("id"));
        inventory.setVariantId(rs.getInt("variant_id"));
        inventory.setProductId(rs.getInt("product_id"));
        inventory.setProductName(rs.getString("product_name"));
        inventory.setVariantName(rs.getString("variant_name"));
        inventory.setSku(rs.getString("sku"));
        inventory.setQuantity(rs.getInt("quantity"));
        inventory.setMinStock(rs.getInt("min_stock"));
        inventory.setUpdatedAt(rs.getTimestamp("updated_at"));
        inventory.setImageUrl(rs.getString("image_url"));

        return inventory;
    }

    private String buildFilter(
            String keyword,
            String status
    ) {

        StringBuilder sql = new StringBuilder();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("""
                WHERE (
                    p.name LIKE ?
                    OR pv.name LIKE ?
                    OR pv.sku LIKE ?
                )
                """);
        }

        if (status != null && !status.isEmpty()) {

            String condition;

            switch (status) {
                case "OUT":
                    condition = "i.quantity = 0";
                    break;

                case "LOW":
                    condition = """
                        i.quantity > 0
                        AND i.quantity <= i.min_stock
                        """;
                    break;

                case "NORMAL":
                    condition = "i.quantity > i.min_stock";
                    break;

                default:
                    condition = null;
            }

            if (condition != null) {

                if (sql.length() > 0) {
                    sql.append(" AND ");
                } else {
                    sql.append(" WHERE ");
                }

                sql.append(condition);
            }
        }

        return sql.toString();
    }

    public List<Inventory> getPage(
            String keyword,
            String status,
            int page,
            int pageSize
    ) {

        List<Inventory> list = new ArrayList<>();

        String filter = buildFilter(keyword, status);

        String sql = BASE_QUERY
                + filter
                + """
                ORDER BY p.name, pv.name
                OFFSET ? ROWS
                FETCH NEXT ? ROWS ONLY
                """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            int index = 1;

            if (keyword != null
                    && !keyword.trim().isEmpty()) {

                String search = "%" + keyword.trim() + "%";

                ps.setString(index++, search);
                ps.setString(index++, search);
                ps.setString(index++, search);
            }

            ps.setInt(index++, (page - 1) * pageSize);
            ps.setInt(index, pageSize);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapResult(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public int count(
            String keyword,
            String status
    ) {

        String filter = buildFilter(keyword, status);

        String sql = """
            SELECT COUNT(*)
            FROM inventories i
            INNER JOIN product_variants pv
                ON i.variant_id = pv.id
            INNER JOIN products p
                ON pv.product_id = p.id
            """ + filter;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            if (keyword != null
                    && !keyword.trim().isEmpty()) {

                String search = "%" + keyword.trim() + "%";

                ps.setString(1, search);
                ps.setString(2, search);
                ps.setString(3, search);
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

    public int getTotalVariants() {

        String sql = "SELECT COUNT(*) FROM inventories";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getTotalQuantity() {

        String sql = """
            SELECT COALESCE(SUM(quantity), 0)
            FROM inventories
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getLowStockCount() {

        String sql = """
            SELECT COUNT(*)
            FROM inventories
            WHERE quantity > 0
              AND quantity <= min_stock
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getOutStockCount() {

        String sql = """
            SELECT COUNT(*)
            FROM inventories
            WHERE quantity = 0
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public Inventory getByVariantId(int variantId) {

        String sql = BASE_QUERY
                + " WHERE i.variant_id = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResult(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean updateMinStock(
            int variantId,
            int minStock
    ) {

        if (minStock < 0) {
            return false;
        }

        String sql = """
            UPDATE inventories
            SET min_stock = ?,
                updated_at = GETDATE()
            WHERE variant_id = ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, minStock);
            ps.setInt(2, variantId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Thay đổi tồn kho và ghi lịch sử trong cùng transaction.
     *
     * type: IMPORT EXPORT ADJUSTMENT
     *
     * Với ADJUSTMENT: referenceCode = ADJUSTMENT_IN hoặc ADJUSTMENT_OUT
     */
    public boolean changeStock(
            int variantId,
            String type,
            int quantity,
            String referenceCode,
            String note,
            Integer createdBy
    ) {

        if (variantId <= 0 || quantity <= 0) {
            return false;
        }

        if (!"IMPORT".equals(type)
                && !"EXPORT".equals(type)
                && !"ADJUSTMENT".equals(type)) {

            return false;
        }

        if ("ADJUSTMENT".equals(type)) {

            if (!"ADJUSTMENT_IN".equals(referenceCode)
                    && !"ADJUSTMENT_OUT".equals(referenceCode)) {

                return false;
            }
        }

        Connection conn = null;

        try {

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int currentQuantity;

            String lockSql = """
                SELECT quantity
                FROM inventories WITH (UPDLOCK, ROWLOCK)
                WHERE variant_id = ?
                """;

            try (PreparedStatement ps
                    = conn.prepareStatement(lockSql)) {

                ps.setInt(1, variantId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }

                    currentQuantity = rs.getInt("quantity");
                }
            }

            boolean isDecrease
                    = "EXPORT".equals(type)
                    || "ADJUSTMENT_OUT".equals(referenceCode);

            if (isDecrease
                    && currentQuantity < quantity) {

                conn.rollback();
                return false;
            }

            String updateSql = """
                UPDATE inventories
                SET quantity = quantity + ?,
                    updated_at = GETDATE()
                WHERE variant_id = ?
                """;

            int delta = isDecrease ? -quantity : quantity;

            try (PreparedStatement ps
                    = conn.prepareStatement(updateSql)) {

                ps.setInt(1, delta);
                ps.setInt(2, variantId);

                if (ps.executeUpdate() != 1) {
                    conn.rollback();
                    return false;
                }
            }

            String transactionSql = """
                INSERT INTO inventory_transactions (
                    variant_id,
                    transaction_type,
                    quantity,
                    reference_code,
                    note,
                    created_by,
                    created_at
                )
                VALUES (?, ?, ?, ?, ?, ?, GETDATE())
                """;

            try (PreparedStatement ps
                    = conn.prepareStatement(transactionSql)) {

                ps.setInt(1, variantId);
                ps.setString(2, type);
                ps.setInt(3, quantity);
                ps.setString(4, referenceCode);
                ps.setString(5, note);

                if (createdBy == null) {
                    ps.setNull(6, Types.INTEGER);
                } else {
                    ps.setInt(6, createdBy);
                }

                ps.executeUpdate();
            }

            conn.commit();

            return true;

        } catch (SQLException e) {

            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            e.printStackTrace();

        } finally {

            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }

        return false;
    }

    /**
     * Danh sách biến thể để nhập kho. Khởi tạo inventory mặc định nếu chưa tồn
     * tại.
     */
    public List<Inventory> getAllVariants() {

        List<Inventory> list = new ArrayList<>();

        String initSql = """
            INSERT INTO inventories (
                variant_id,
                quantity,
                min_stock
            )
            SELECT pv.id, 0, 5
            FROM product_variants pv
            WHERE NOT EXISTS (
                SELECT 1
                FROM inventories i
                WHERE i.variant_id = pv.id
            )
            """;

        String sql = BASE_QUERY
                + " ORDER BY p.name, pv.name";

        try (Connection conn = DBConnection.getConnection()) {

            try (PreparedStatement ps
                    = conn.prepareStatement(initSql)) {

                ps.executeUpdate();
            }

            try (PreparedStatement ps
                    = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapResult(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}
