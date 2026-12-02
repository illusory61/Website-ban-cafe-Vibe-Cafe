package com.vibecafe.dao;

import com.vibecafe.model.DashboardStats;
import com.vibecafe.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {

    public DashboardStats getStatistics() {

        DashboardStats stats = new DashboardStats();

        stats.setRevenue(BigDecimal.ZERO);

        String revenueSql = """
            SELECT COALESCE(SUM(total_amount), 0)
            FROM orders
            WHERE status = 'COMPLETED'
            """;

        String ordersSql = """
            SELECT COUNT(*)
            FROM orders
            """;

        String pendingOrdersSql = """
            SELECT COUNT(*)
            FROM orders
            WHERE status = 'PENDING'
            """;

        String customersSql = """
            SELECT COUNT(*)
            FROM users
            WHERE role_id = 3
            """;

        String productsSql = """
            SELECT COUNT(*)
            FROM products
            """;

        String lowStockSql = """
            SELECT COUNT(*)
            FROM inventories
            WHERE quantity <= 10
            """;

        try (Connection conn = DBConnection.getConnection()) {

            // Doanh thu
            try (PreparedStatement ps
                    = conn.prepareStatement(revenueSql); ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    stats.setRevenue(rs.getBigDecimal(1));
                }
            }

            // Tổng đơn hàng
            try (PreparedStatement ps
                    = conn.prepareStatement(ordersSql); ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    stats.setTotalOrders(rs.getInt(1));
                }
            }

            // Đơn chờ xử lý
            try (PreparedStatement ps
                    = conn.prepareStatement(pendingOrdersSql); ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    stats.setPendingOrders(rs.getInt(1));
                }
            }

            // Khách hàng
            try (PreparedStatement ps
                    = conn.prepareStatement(customersSql); ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    stats.setTotalCustomers(rs.getInt(1));
                }
            }

            // Sản phẩm
            try (PreparedStatement ps
                    = conn.prepareStatement(productsSql); ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    stats.setTotalProducts(rs.getInt(1));
                }
            }

            // Sản phẩm tồn kho thấp
            try (PreparedStatement ps
                    = conn.prepareStatement(lowStockSql); ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    stats.setLowStockProducts(rs.getInt(1));
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return stats;
    }
}
