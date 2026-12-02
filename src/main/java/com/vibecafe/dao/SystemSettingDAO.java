package com.vibecafe.dao;

import com.vibecafe.model.SystemSetting;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SystemSettingDAO {

    public List<SystemSetting> getAll() {

        List<SystemSetting> list = new ArrayList<>();

        String sql = """
            SELECT id, setting_key, setting_value,
                   setting_group, description
            FROM system_settings
            ORDER BY setting_group, setting_key
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                SystemSetting s = new SystemSetting();

                s.setId(rs.getInt("id"));
                s.setSettingKey(rs.getString("setting_key"));
                s.setSettingValue(rs.getString("setting_value"));
                s.setSettingGroup(rs.getString("setting_group"));
                s.setDescription(rs.getString("description"));

                list.add(s);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public String getValue(String key) {

        String sql = """
            SELECT setting_value
            FROM system_settings
            WHERE setting_key = ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, key);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean update(String key, String value, Integer adminId) {

        String sql = """
            UPDATE system_settings
            SET setting_value = ?,
                updated_at = GETDATE(),
                updated_by = ?
            WHERE setting_key = ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, value);

            if (adminId == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, adminId);
            }

            ps.setString(3, key);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateMany(
            List<SystemSetting> settings,
            Integer adminId) {

        String sql = """
            UPDATE system_settings
            SET setting_value = ?,
                updated_at = GETDATE(),
                updated_by = ?
            WHERE setting_key = ?
            """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                for (SystemSetting setting : settings) {

                    ps.setString(1, setting.getSettingValue());

                    if (adminId == null) {
                        ps.setNull(2, Types.INTEGER);
                    } else {
                        ps.setInt(2, adminId);
                    }

                    ps.setString(3, setting.getSettingKey());

                    ps.addBatch();
                }

                ps.executeBatch();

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
}
