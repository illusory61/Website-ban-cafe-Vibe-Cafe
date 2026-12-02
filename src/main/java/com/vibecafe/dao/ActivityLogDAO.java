package com.vibecafe.dao;

import com.vibecafe.model.ActivityLog;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActivityLogDAO {

    public boolean insert(ActivityLog log) {

        String sql = """
            INSERT INTO activity_logs
            (
                user_id,
                username,
                action,
                module_name,
                description,
                ip_address,
                created_at
            )
            VALUES (?, ?, ?, ?, ?, ?, GETDATE())
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            if (log.getUserId() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, log.getUserId());
            }

            ps.setString(2, log.getUsername());
            ps.setString(3, log.getAction());
            ps.setString(4, log.getModuleName());
            ps.setString(5, log.getDescription());
            ps.setString(6, log.getIpAddress());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public List<ActivityLog> getPage(
            String keyword,
            String module,
            int page,
            int pageSize) {

        List<ActivityLog> list = new ArrayList<>();

        String sql = """
            SELECT
                id,
                user_id,
                username,
                action,
                module_name,
                description,
                ip_address,
                created_at
            FROM activity_logs
            WHERE
                (? IS NULL OR username LIKE ?)
                AND (? IS NULL OR module_name = ?)
            ORDER BY created_at DESC, id DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            keyword = normalize(keyword);
            module = normalize(module);

            ps.setString(1, keyword);
            ps.setString(2, keyword == null ? null : "%" + keyword + "%");

            ps.setString(3, module);
            ps.setString(4, module);

            ps.setInt(5, (page - 1) * pageSize);
            ps.setInt(6, pageSize);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    ActivityLog log = map(rs);
                    list.add(log);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public int count(String keyword, String module) {

        String sql = """
            SELECT COUNT(*)
            FROM activity_logs
            WHERE
                (? IS NULL OR username LIKE ?)
                AND (? IS NULL OR module_name = ?)
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            keyword = normalize(keyword);
            module = normalize(module);

            ps.setString(1, keyword);
            ps.setString(2, keyword == null ? null : "%" + keyword + "%");

            ps.setString(3, module);
            ps.setString(4, module);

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

    public List<String> getModules() {

        List<String> list = new ArrayList<>();

        String sql = """
            SELECT DISTINCT module_name
            FROM activity_logs
            WHERE module_name IS NOT NULL
            ORDER BY module_name
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(rs.getString(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    private ActivityLog map(ResultSet rs) throws SQLException {

        ActivityLog log = new ActivityLog();

        log.setId(rs.getLong("id"));

        int userId = rs.getInt("user_id");

        log.setUserId(
                rs.wasNull() ? null : userId
        );

        log.setUsername(rs.getString("username"));
        log.setAction(rs.getString("action"));
        log.setModuleName(rs.getString("module_name"));
        log.setDescription(rs.getString("description"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setCreatedAt(rs.getTimestamp("created_at"));

        return log;
    }

    private String normalize(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
