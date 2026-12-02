package com.vibecafe.dao;

import com.vibecafe.model.Brand;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BrandDAO {

    private Brand mapResult(ResultSet rs) throws SQLException {

        Brand b = new Brand();

        b.setId(rs.getInt("id"));
        b.setName(rs.getString("name"));
        b.setDescription(rs.getString("description"));
        b.setStatus(rs.getBoolean("status"));
        b.setCreatedAt(rs.getTimestamp("created_at"));
        b.setUpdatedAt(rs.getTimestamp("updated_at"));

        return b;
    }

    public List<Brand> getPage(
            String keyword,
            int page,
            int pageSize
    ) {

        List<Brand> list = new ArrayList<>();

        String sql = """
            SELECT id, name, description, status,
                   created_at, updated_at
            FROM brands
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

    public int count(String keyword) {

        String sql = """
            SELECT COUNT(*)
            FROM brands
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

    public List<Brand> getAll() {

        List<Brand> list = new ArrayList<>();

        String sql = """
            SELECT id, name, description, status,
                   created_at, updated_at
            FROM brands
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

    public Brand getById(int id) {

        String sql = """
            SELECT id, name, description, status,
                   created_at, updated_at
            FROM brands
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

    public boolean existsByName(
            String name,
            int excludeId
    ) {

        String sql = """
            SELECT COUNT(*)
            FROM brands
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

    public boolean insert(Brand b) {

        String sql = """
            INSERT INTO brands
                (name, description, status, created_at)
            VALUES
                (?, ?, ?, SYSDATETIME())
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, b.getName());
            ps.setString(2, b.getDescription());
            ps.setBoolean(3, b.isStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean update(Brand b) {

        String sql = """
            UPDATE brands
            SET name = ?,
                description = ?,
                status = ?,
                updated_at = SYSDATETIME()
            WHERE id = ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, b.getName());
            ps.setString(2, b.getDescription());
            ps.setBoolean(3, b.isStatus());
            ps.setInt(4, b.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean hasProducts(int brandId) {

        String sql = """
            SELECT COUNT(*)
            FROM products
            WHERE brand_id = ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, brandId);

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

    public boolean delete(int id) {

        if (hasProducts(id)) {
            return false;
        }

        String sql = """
            DELETE FROM brands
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

    public boolean toggleStatus(int id) {

        String sql = """
            UPDATE brands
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
