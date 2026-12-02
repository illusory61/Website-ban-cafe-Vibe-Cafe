package com.vibecafe.dao;

import com.vibecafe.model.CategoryReport;
import com.vibecafe.model.OrderStatusReport;
import com.vibecafe.model.ReportSummary;
import com.vibecafe.model.SalesReportPoint;
import com.vibecafe.model.TopProductReport;
import com.vibecafe.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    // =====================================================
    // 1. TỔNG QUAN
    // =====================================================
    public ReportSummary getSummary(Date fromDate, Date toDate) {

        ReportSummary summary = new ReportSummary();

        String sql = """
            SELECT
                COUNT(*) AS total_orders,

                SUM(CASE
                    WHEN status = 'COMPLETED' THEN 1
                    ELSE 0
                END) AS completed_orders,

                SUM(CASE
                    WHEN status = 'CANCELLED' THEN 1
                    ELSE 0
                END) AS cancelled_orders,

                SUM(CASE
                    WHEN status = 'COMPLETED'
                    THEN total_amount
                    ELSE 0
                END) AS revenue

            FROM orders
            WHERE created_at >= ?
              AND created_at < ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, startOfDay(fromDate));
            ps.setTimestamp(2, nextDay(toDate));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    summary.setTotalOrders(rs.getInt("total_orders"));
                    summary.setCompletedOrders(
                            rs.getInt("completed_orders")
                    );
                    summary.setCancelledOrders(
                            rs.getInt("cancelled_orders")
                    );
                    summary.setRevenue(
                            rs.getDouble("revenue")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        summary.setNewCustomers(
                getNewCustomers(fromDate, toDate)
        );

        summary.setTotalSold(
                getTotalSold(fromDate, toDate)
        );

        return summary;
    }

    // =====================================================
    // 2. KHÁCH HÀNG MỚI
    // =====================================================
    public int getNewCustomers(Date fromDate, Date toDate) {

        String sql = """
            SELECT COUNT(*)
            FROM users u
            INNER JOIN roles r ON u.role_id = r.id
            WHERE UPPER(r.name) = 'CUSTOMER'
              AND u.created_at >= ?
              AND u.created_at < ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, startOfDay(fromDate));
            ps.setTimestamp(2, nextDay(toDate));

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

    // =====================================================
    // 3. TỔNG SỐ LƯỢNG SẢN PHẨM ĐÃ BÁN
    // =====================================================
    public int getTotalSold(Date fromDate, Date toDate) {

        String sql = """
            SELECT ISNULL(SUM(oi.quantity), 0)
            FROM order_items oi
            INNER JOIN orders o ON oi.order_id = o.id
            WHERE o.status = 'COMPLETED'
              AND o.created_at >= ?
              AND o.created_at < ?
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, startOfDay(fromDate));
            ps.setTimestamp(2, nextDay(toDate));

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

    // =====================================================
    // 4. DOANH THU THEO NGÀY
    // =====================================================
    public List<SalesReportPoint> getDailySales(
            Date fromDate, Date toDate) {

        List<SalesReportPoint> list = new ArrayList<>();

        String sql = """
            SELECT
                CAST(created_at AS DATE) AS report_date,
                SUM(total_amount) AS revenue,
                COUNT(*) AS order_count
            FROM orders
            WHERE status = 'COMPLETED'
              AND created_at >= ?
              AND created_at < ?
            GROUP BY CAST(created_at AS DATE)
            ORDER BY report_date
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, startOfDay(fromDate));
            ps.setTimestamp(2, nextDay(toDate));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Date reportDate = rs.getDate("report_date");

                    SalesReportPoint point = new SalesReportPoint();

                    point.setLabel(reportDate.toString());
                    point.setRevenue(rs.getDouble("revenue"));
                    point.setOrderCount(rs.getInt("order_count"));

                    list.add(point);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // =====================================================
    // 5. TOP 10 SẢN PHẨM
    // =====================================================
    public List<TopProductReport> getTopProducts(
            Date fromDate, Date toDate) {

        List<TopProductReport> list = new ArrayList<>();

        String sql = """
            SELECT TOP 10
                oi.product_name,
                SUM(oi.quantity) AS quantity_sold,
                SUM(oi.subtotal) AS revenue
            FROM order_items oi
            INNER JOIN orders o ON oi.order_id = o.id
            WHERE o.status = 'COMPLETED'
              AND o.created_at >= ?
              AND o.created_at < ?
            GROUP BY oi.product_name
            ORDER BY quantity_sold DESC
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, startOfDay(fromDate));
            ps.setTimestamp(2, nextDay(toDate));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    TopProductReport product
                            = new TopProductReport();

                    product.setProductName(
                            rs.getString("product_name")
                    );

                    product.setQuantitySold(
                            rs.getInt("quantity_sold")
                    );

                    product.setRevenue(
                            rs.getDouble("revenue")
                    );

                    list.add(product);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        calculateTopProductPercentages(list);

        return list;
    }

    private void calculateTopProductPercentages(
            List<TopProductReport> list) {

        int max = 0;

        for (TopProductReport product : list) {
            max = Math.max(max, product.getQuantitySold());
        }

        for (TopProductReport product : list) {

            double percentage = max == 0
                    ? 0
                    : (product.getQuantitySold() * 100.0 / max);

            product.setPercentage(percentage);
        }
    }

    // =====================================================
    // 6. DOANH THU THEO DANH MỤC
    // =====================================================
    public List<CategoryReport> getCategoryReport(
            Date fromDate, Date toDate) {

        List<CategoryReport> list = new ArrayList<>();

        String sql = """
            SELECT
                c.id AS category_id,
                c.name AS category_name,
                SUM(oi.quantity) AS quantity_sold,
                SUM(oi.subtotal) AS revenue
            FROM order_items oi
            INNER JOIN orders o ON oi.order_id = o.id
            INNER JOIN product_variants pv
                ON oi.variant_id = pv.id
            INNER JOIN products p
                ON pv.product_id = p.id
            INNER JOIN categories c
                ON p.category_id = c.id
            WHERE o.status = 'COMPLETED'
              AND o.created_at >= ?
              AND o.created_at < ?
            GROUP BY c.id, c.name
            ORDER BY revenue DESC
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, startOfDay(fromDate));
            ps.setTimestamp(2, nextDay(toDate));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    CategoryReport category
                            = new CategoryReport();

                    category.setCategoryId(
                            rs.getInt("category_id")
                    );

                    category.setCategoryName(
                            rs.getString("category_name")
                    );

                    category.setQuantitySold(
                            rs.getInt("quantity_sold")
                    );

                    category.setRevenue(
                            rs.getDouble("revenue")
                    );

                    list.add(category);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        calculateCategoryPercentages(list);

        return list;
    }

    private void calculateCategoryPercentages(
            List<CategoryReport> list) {

        double totalRevenue = 0;

        for (CategoryReport category : list) {
            totalRevenue += category.getRevenue();
        }

        for (CategoryReport category : list) {

            double percentage = totalRevenue == 0
                    ? 0
                    : category.getRevenue() * 100.0 / totalRevenue;

            category.setPercentage(percentage);
        }
    }

    // =====================================================
    // 7. ĐƠN HÀNG THEO TRẠNG THÁI
    // =====================================================
    public List<OrderStatusReport> getOrderStatusReport(
            Date fromDate, Date toDate) {

        List<OrderStatusReport> list = new ArrayList<>();

        String sql = """
            SELECT status, COUNT(*) AS total
            FROM orders
            WHERE created_at >= ?
              AND created_at < ?
            GROUP BY status
            ORDER BY total DESC
            """;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, startOfDay(fromDate));
            ps.setTimestamp(2, nextDay(toDate));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    OrderStatusReport report
                            = new OrderStatusReport();

                    report.setStatus(
                            rs.getString("status")
                    );

                    report.setCount(
                            rs.getInt("total")
                    );

                    list.add(report);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        calculateOrderPercentages(list);

        return list;
    }

    private void calculateOrderPercentages(
            List<OrderStatusReport> list) {

        int total = 0;

        for (OrderStatusReport report : list) {
            total += report.getCount();
        }

        for (OrderStatusReport report : list) {

            double percentage = total == 0
                    ? 0
                    : report.getCount() * 100.0 / total;

            report.setPercentage(percentage);
        }
    }

    // =====================================================
    // 8. HÀM THỜI GIAN
    // =====================================================
    private Timestamp startOfDay(Date date) {

        return Timestamp.valueOf(
                date.toLocalDate().atStartOfDay()
        );
    }

    private Timestamp nextDay(Date date) {

        return Timestamp.valueOf(
                date.toLocalDate().plusDays(1).atStartOfDay()
        );
    }
}
