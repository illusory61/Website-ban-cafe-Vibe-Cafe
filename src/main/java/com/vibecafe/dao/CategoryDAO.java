package com.vibecafe.dao;

import com.vibecafe.model.Category;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    private Category mapResult(ResultSet rs) throws SQLException {

        Category c = new Category();

        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setDescription(rs.getString("description"));
        c.setStatus(rs.getBoolean("status"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setUpdatedAt(rs.getTimestamp("updated_at"));

        return c;
    }

    // Lấy toàn bộ danh mục
    public List<Category> getAll() {

        List<Category> list = new ArrayList<>();

        String sql = """
            SELECT id, name, description, status,
                   created_at, updated_at
            FROM categories
            ORDER BY id DESC
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResult(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Lấy danh mục theo ID
    public Category getById(int id) {

        String sql = """
            SELECT id, name, description, status,
                   created_at, updated_at
            FROM categories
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

    // Tìm kiếm danh mục
    public List<Category> search(String keyword) {

        List<Category> list = new ArrayList<>();

        String sql = """
            SELECT id, name, description, status,
                   created_at, updated_at
            FROM categories
            WHERE name LIKE ?
            ORDER BY id DESC
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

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

    // Đếm tổng danh mục
    public int count(String keyword) {

        String sql = """
            SELECT COUNT(*)
            FROM categories
            WHERE name LIKE ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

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

    // Phân trang
    public List<Category> getPage(
            String keyword,
            int page,
            int pageSize
    ) {

        List<Category> list = new ArrayList<>();

        String sql = """
            SELECT id, name, description, status,
                   created_at, updated_at
            FROM categories
            WHERE name LIKE ?
            ORDER BY id DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setInt(2, (page - 1) * pageSize);
            ps.setInt(3, pageSize);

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

    // Kiểm tra trùng tên
    public boolean existsByName(
            String name,
            int excludeId
    ) {

        String sql = """
            SELECT COUNT(*)
            FROM categories
            WHERE name = ?
              AND id <> ?
            """;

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

    // Thêm danh mục
    public boolean insert(Category c) {

        String sql = """
            INSERT INTO categories
                (name, description, status, created_at)
            VALUES
                (?, ?, ?, SYSDATETIME())
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getName());
            ps.setString(2, c.getDescription());
            ps.setBoolean(3, c.isStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Cập nhật danh mục
    public boolean update(Category c) {

        String sql = """
            UPDATE categories
            SET name = ?,
                description = ?,
                status = ?,
                updated_at = SYSDATETIME()
            WHERE id = ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getName());
            ps.setString(2, c.getDescription());
            ps.setBoolean(3, c.isStatus());
            ps.setInt(4, c.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Kiểm tra danh mục đang được sản phẩm sử dụng
    public boolean hasProducts(int categoryId) {

        String sql = """
            SELECT COUNT(*)
            FROM products
            WHERE category_id = ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categoryId);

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

    // Xóa danh mục
    public boolean delete(int id) {

        if (hasProducts(id)) {
            return false;
        }

        String sql = """
            DELETE FROM categories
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

    // Bật / tắt trạng thái
    public boolean toggleStatus(int id) {

        String sql = """
            UPDATE categories
            SET status = CASE
                WHEN status = 1 THEN 0
                ELSE 1
            END,
            updated_at = SYSDATETIME()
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
}
