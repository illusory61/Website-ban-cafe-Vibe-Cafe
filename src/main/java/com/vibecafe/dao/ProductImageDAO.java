package com.vibecafe.dao;

import com.vibecafe.model.ProductImage;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductImageDAO {

    // =========================================
    // 1. MAP RESULT SET
    // =========================================
    private ProductImage mapResult(ResultSet rs)
            throws SQLException {

        ProductImage image = new ProductImage();

        image.setId(rs.getInt("id"));
        image.setProductId(rs.getInt("product_id"));
        image.setImageUrl(rs.getString("image_url"));
        image.setPrimary(rs.getBoolean("is_primary"));
        image.setSortOrder(rs.getInt("sort_order"));
        image.setCreatedAt(rs.getTimestamp("created_at"));

        return image;
    }

    // =========================================
    // 2. GET ALL IMAGES BY PRODUCT ID
    // =========================================
    public List<ProductImage> getByProductId(int productId) {

        List<ProductImage> list = new ArrayList<>();

        String sql = """
            SELECT id, product_id, image_url,
                   is_primary, sort_order, created_at
            FROM product_images
            WHERE product_id = ?
            ORDER BY is_primary DESC, sort_order ASC, id ASC
        """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);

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

    // =========================================
    // 3. GET IMAGE BY ID
    // =========================================
    public ProductImage getById(int id) {

        String sql = """
            SELECT id, product_id, image_url,
                   is_primary, sort_order, created_at
            FROM product_images
            WHERE id = ?
        """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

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

    // =========================================
    // 4. GET PRIMARY IMAGE BY PRODUCT ID
    // =========================================
    public ProductImage getPrimaryImage(int productId) {

        String sql = """
            SELECT TOP 1 id, product_id, image_url,
                   is_primary, sort_order, created_at
            FROM product_images
            WHERE product_id = ?
            ORDER BY is_primary DESC, sort_order ASC, id ASC
        """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);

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

    // =========================================
    // 5. INSERT IMAGE
    // =========================================
    public boolean insert(ProductImage image) {

        String sql = """
            INSERT INTO product_images
                (product_id, image_url, is_primary, sort_order)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, image.getProductId());
            ps.setString(2, image.getImageUrl());
            ps.setBoolean(3, image.isPrimary());
            ps.setInt(4, image.getSortOrder());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================================
    // 6. UPDATE IMAGE
    // =========================================
    public boolean update(ProductImage image) {

        String sql = """
            UPDATE product_images
            SET image_url = ?,
                is_primary = ?,
                sort_order = ?
            WHERE id = ?
              AND product_id = ?
        """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, image.getImageUrl());
            ps.setBoolean(2, image.isPrimary());
            ps.setInt(3, image.getSortOrder());
            ps.setInt(4, image.getId());
            ps.setInt(5, image.getProductId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================================
    // 7. DELETE IMAGE BY ID
    // =========================================
    public boolean delete(int id) {

        String sql = """
            DELETE FROM product_images
            WHERE id = ?
        """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================================
    // 8. DELETE ALL IMAGES BY PRODUCT ID
    // =========================================
    public boolean deleteByProductId(int productId) {

        String sql = """
            DELETE FROM product_images
            WHERE product_id = ?
        """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);

            ps.executeUpdate();

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================================
    // 9. SET PRIMARY IMAGE
    // =========================================
    public boolean setPrimaryImage(int productId, int imageId) {

        String sqlReset = """
            UPDATE product_images
            SET is_primary = 0
            WHERE product_id = ?
        """;

        String sqlSet = """
            UPDATE product_images
            SET is_primary = 1
            WHERE product_id = ?
              AND id = ?
        """;

        Connection conn = null;

        try {

            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Reset all images
            try (PreparedStatement ps = conn.prepareStatement(sqlReset)) {
                ps.setInt(1, productId);
                ps.executeUpdate();
            }

            // Set selected image as primary
            try (PreparedStatement ps = conn.prepareStatement(sqlSet)) {
                ps.setInt(1, productId);
                ps.setInt(2, imageId);

                int affected = ps.executeUpdate();

                if (affected == 0) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {

            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackException) {
                    rollbackException.printStackTrace();
                }
            }

            e.printStackTrace();
            return false;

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
    }

    // =========================================
    // 10. UPDATE SORT ORDER
    // =========================================
    public boolean updateSortOrder(int id, int productId, int sortOrder) {

        String sql = """
            UPDATE product_images
            SET sort_order = ?
            WHERE id = ?
              AND product_id = ?
        """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, sortOrder);
            ps.setInt(2, id);
            ps.setInt(3, productId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // =========================================
    // 11. COUNT IMAGES BY PRODUCT
    // =========================================
    public int countByProductId(int productId) {

        String sql = """
            SELECT COUNT(*)
            FROM product_images
            WHERE product_id = ?
        """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);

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
}
