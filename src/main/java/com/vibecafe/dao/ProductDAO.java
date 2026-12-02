package com.vibecafe.dao;

import com.vibecafe.model.Product;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private Product mapResult(ResultSet rs) throws SQLException {
        Product p = new Product();

        p.setId(rs.getInt("id"));
        p.setCategoryId(rs.getInt("category_id"));

        int brandId = rs.getInt("brand_id");
        p.setBrandId(rs.wasNull() ? null : brandId);

        p.setName(rs.getString("name"));
        p.setSlug(rs.getString("slug"));
        p.setDescription(rs.getString("description"));
        p.setBasePrice(rs.getDouble("base_price"));
        p.setImageUrl(rs.getString("image_url"));
        p.setStatus(rs.getBoolean("status"));

        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setUpdatedAt(rs.getTimestamp("updated_at"));

        p.setCategoryName(rs.getString("category_name"));
        p.setBrandName(rs.getString("brand_name"));

        return p;
    }

    private String baseQuery() {
        return """
    SELECT 
            p.id,
            p.category_id,
            p.brand_id,
            p.name,
            p.slug,
            p.description,
            p.base_price,
            COALESCE(pi.image_url, p.image_url) AS image_url,
            p.status,
            p.created_at,
            p.updated_at,
            c.name AS category_name,
            b.name AS brand_name
        FROM products p
        INNER JOIN categories c ON p.category_id = c.id
        LEFT JOIN brands b ON p.brand_id = b.id
        OUTER APPLY (
            SELECT TOP 1 image_url
            FROM product_images
            WHERE product_id = p.id
              AND is_primary = 1
            ORDER BY id DESC
        ) pi
        """;
    }

    // Lấy danh sách có tìm kiếm và lọc
    public List<Product> getPage(
            String keyword,
            int categoryId,
            int brandId,
            int statusFilter,
            int page,
            int pageSize) {

        List<Product> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder(baseQuery());
        sql.append(" WHERE 1=1 ");

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND p.name LIKE ? ");
        }

        if (categoryId > 0) {
            sql.append(" AND p.category_id = ? ");
        }

        if (brandId > 0) {
            sql.append(" AND p.brand_id = ? ");
        }

        if (statusFilter >= 0) {
            sql.append(" AND p.status = ? ");
        }

        sql.append(" ORDER BY p.id DESC ")
                .append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ");

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(index++, "%" + keyword.trim() + "%");
            }

            if (categoryId > 0) {
                ps.setInt(index++, categoryId);
            }

            if (brandId > 0) {
                ps.setInt(index++, brandId);
            }

            if (statusFilter >= 0) {
                ps.setInt(index++, statusFilter);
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

    // Đếm số sản phẩm theo điều kiện
    public int count(
            String keyword,
            int categoryId,
            int brandId,
            int statusFilter) {

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM products p WHERE 1=1 "
        );

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND p.name LIKE ? ");
        }

        if (categoryId > 0) {
            sql.append(" AND p.category_id = ? ");
        }

        if (brandId > 0) {
            sql.append(" AND p.brand_id = ? ");
        }

        if (statusFilter >= 0) {
            sql.append(" AND p.status = ? ");
        }

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(index++, "%" + keyword.trim() + "%");
            }

            if (categoryId > 0) {
                ps.setInt(index++, categoryId);
            }

            if (brandId > 0) {
                ps.setInt(index++, brandId);
            }

            if (statusFilter >= 0) {
                ps.setInt(index, statusFilter);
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

    // Lấy sản phẩm theo ID
    public Product getById(int id) {
        String sql = baseQuery() + " WHERE p.id = ? ";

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

    // Kiểm tra tên sản phẩm trùng
    public boolean existsByName(String name, int excludeId) {
        String sql = "SELECT COUNT(*) FROM products "
                + "WHERE name = ? AND id <> ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, excludeId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Thêm sản phẩm
    public boolean insert(Product p) {
        String sql = "INSERT INTO products "
                + "(category_id, brand_id, name, slug, description, "
                + "base_price, image_url, status, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, SYSDATETIME())";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getCategoryId());

            if (p.getBrandId() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, p.getBrandId());
            }

            ps.setString(3, p.getName());
            ps.setString(4, p.getSlug());
            ps.setString(5, p.getDescription());
            ps.setDouble(6, p.getBasePrice());
            ps.setString(7, p.getImageUrl());
            ps.setBoolean(8, p.isStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Cập nhật sản phẩm
    public boolean update(Product p) {
        String sql = "UPDATE products SET "
                + "category_id = ?, brand_id = ?, name = ?, slug = ?, "
                + "description = ?, base_price = ?, image_url = ?, "
                + "status = ?, updated_at = SYSDATETIME() "
                + "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getCategoryId());

            if (p.getBrandId() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, p.getBrandId());
            }

            ps.setString(3, p.getName());
            ps.setString(4, p.getSlug());
            ps.setString(5, p.getDescription());
            ps.setDouble(6, p.getBasePrice());
            ps.setString(7, p.getImageUrl());
            ps.setBoolean(8, p.isStatus());
            ps.setInt(9, p.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Kiểm tra đơn hàng có liên quan
    public boolean hasOrderItems(int productId) {
        String sql = "SELECT COUNT(*) FROM order_items "
                + "WHERE product_id = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Xóa sản phẩm
    public boolean delete(int id) {
        if (hasOrderItems(id)) {
            return false;
        }

        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Thay đổi trạng thái
    public boolean toggleStatus(int id) {
        String sql = "UPDATE products "
                + "SET status = CASE WHEN status = 1 THEN 0 ELSE 1 END, "
                + "updated_at = SYSDATETIME() "
                + "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
