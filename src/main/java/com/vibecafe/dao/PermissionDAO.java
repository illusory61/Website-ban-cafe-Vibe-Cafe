package com.vibecafe.dao;

import com.vibecafe.model.Permission;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PermissionDAO {

    // Lấy toàn bộ quyền
    public List<Permission> getAll() {

        List<Permission> list = new ArrayList<>();

        String sql = """
            SELECT id, permission_code, permission_name,
                   module_name, description
            FROM permissions
            ORDER BY module_name, permission_name
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Permission p = new Permission();

                p.setId(rs.getInt("id"));
                p.setPermissionCode(rs.getString("permission_code"));
                p.setPermissionName(rs.getString("permission_name"));
                p.setModuleName(rs.getString("module_name"));
                p.setDescription(rs.getString("description"));

                list.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Lấy quyền của role
    public List<Permission> getByRole(int roleId) {

        List<Permission> list = new ArrayList<>();

        String sql = """
            SELECT
                p.id,
                p.permission_code,
                p.permission_name,
                p.module_name,
                p.description,
                CASE
                    WHEN rp.permission_id IS NULL THEN 0
                    ELSE 1
                END AS granted
            FROM permissions p
            LEFT JOIN role_permissions rp
                ON rp.permission_id = p.id
                AND rp.role_id = ?
            ORDER BY p.module_name, p.permission_name
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roleId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Permission p = new Permission();

                    p.setId(rs.getInt("id"));
                    p.setPermissionCode(
                            rs.getString("permission_code")
                    );
                    p.setPermissionName(
                            rs.getString("permission_name")
                    );
                    p.setModuleName(
                            rs.getString("module_name")
                    );
                    p.setDescription(
                            rs.getString("description")
                    );
                    p.setGranted(
                            rs.getBoolean("granted")
                    );

                    list.add(p);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Cập nhật quyền role
    public boolean updateRolePermissions(
            int roleId,
            int[] permissionIds) {

        String deleteSql = """
            DELETE FROM role_permissions
            WHERE role_id = ?
            """;

        String insertSql = """
            INSERT INTO role_permissions
            (role_id, permission_id)
            VALUES (?, ?)
            """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                try (PreparedStatement deletePs
                        = conn.prepareStatement(deleteSql)) {

                    deletePs.setInt(1, roleId);
                    deletePs.executeUpdate();
                }

                if (permissionIds != null) {

                    try (PreparedStatement insertPs
                            = conn.prepareStatement(insertSql)) {

                        for (int permissionId : permissionIds) {

                            insertPs.setInt(1, roleId);
                            insertPs.setInt(2, permissionId);

                            insertPs.addBatch();
                        }

                        insertPs.executeBatch();
                    }
                }

                conn.commit();

                return true;

            } catch (SQLException e) {

                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Kiểm tra role có quyền không
    public boolean hasPermission(
            int roleId,
            String permissionCode) {

        String sql = """
            SELECT COUNT(*)
            FROM role_permissions rp
            INNER JOIN permissions p
                ON rp.permission_id = p.id
            WHERE rp.role_id = ?
              AND p.permission_code = ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roleId);
            ps.setString(2, permissionCode);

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
}
