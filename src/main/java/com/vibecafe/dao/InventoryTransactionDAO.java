package com.vibecafe.dao;

import com.vibecafe.model.InventoryTransaction;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryTransactionDAO {

    private InventoryTransaction mapResult(
            ResultSet rs
    ) throws SQLException {

        InventoryTransaction t
                = new InventoryTransaction();

        t.setId(rs.getInt("id"));
        t.setVariantId(rs.getInt("variant_id"));
        t.setProductName(rs.getString("product_name"));
        t.setVariantName(rs.getString("variant_name"));
        t.setSku(rs.getString("sku"));

        t.setTransactionType(
                rs.getString("transaction_type")
        );

        t.setQuantity(rs.getInt("quantity"));
        t.setReferenceCode(
                rs.getString("reference_code")
        );

        t.setNote(rs.getString("note"));

        t.setCreatedBy(rs.getInt("created_by"));
        t.setCreatedByName(
                rs.getString("created_by_name")
        );

        t.setCreatedAt(
                rs.getTimestamp("created_at")
        );

        return t;
    }

    private String filterSQL(String type) {

        if (type == null || type.isEmpty()) {
            return "";
        }

        return " WHERE t.transaction_type = ? ";
    }

    private String baseSQL() {

        return """
            SELECT
                t.id,
                t.variant_id,
                p.name AS product_name,
                pv.name AS variant_name,
                pv.sku,
                t.transaction_type,
                t.quantity,
                t.reference_code,
                t.note,
                t.created_by,
                u.full_name AS created_by_name,
                t.created_at
            FROM inventory_transactions t
            INNER JOIN product_variants pv
                ON t.variant_id = pv.id
            INNER JOIN products p
                ON pv.product_id = p.id
            LEFT JOIN users u
                ON t.created_by = u.id
            """;
    }

    public List<InventoryTransaction> getPage(
            String type,
            int page,
            int pageSize
    ) {

        List<InventoryTransaction> list
                = new ArrayList<>();

        String sql = baseSQL()
                + filterSQL(type)
                + """
                ORDER BY t.created_at DESC, t.id DESC
                OFFSET ? ROWS
                FETCH NEXT ? ROWS ONLY
                """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps
                = conn.prepareStatement(sql)) {

            int index = 1;

            if (type != null && !type.isEmpty()) {
                ps.setString(index++, type);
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

    public int count(String type) {

        String sql = """
            SELECT COUNT(*)
            FROM inventory_transactions t
            """ + filterSQL(type);

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps
                = conn.prepareStatement(sql)) {

            if (type != null && !type.isEmpty()) {
                ps.setString(1, type);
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

    public int getTodayCount() {

        String sql = """
            SELECT COUNT(*)
            FROM inventory_transactions
            WHERE CAST(created_at AS DATE)
                = CAST(GETDATE() AS DATE)
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps
                = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}
