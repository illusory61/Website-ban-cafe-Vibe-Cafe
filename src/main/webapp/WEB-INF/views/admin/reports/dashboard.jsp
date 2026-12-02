<%-- 
    Document   : dashboard
    Created on : Nov 30, 2026, 6:16:50 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Báo cáo | Vibe Café Admin</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/report-admin.css">

    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

</head>

<body>

<jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

<div class="admin-main">

    <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

    <div class="report-page">

        <!-- HEADER -->

        <div class="report-header">

            <div>
                <h1>Báo cáo & thống kê</h1>
                <p>Theo dõi hoạt động kinh doanh Vibe Café.</p>
            </div>

        </div>

        <!-- ERROR -->

        <c:if test="${not empty error}">

            <div class="report-alert">
                <c:out value="${error}"/>
            </div>

        </c:if>

        <!-- FILTER -->

        <div class="report-filter-card">

            <form method="get"
                  action="${pageContext.request.contextPath}/admin/reports">

                <div class="report-filter-grid">

                    <div class="report-filter-item">

                        <label>Từ ngày</label>

                        <input type="date"
                               name="from"
                               value="${from}"
                               required>

                    </div>

                    <div class="report-filter-item">

                        <label>Đến ngày</label>

                        <input type="date"
                               name="to"
                               value="${to}"
                               required>

                    </div>

                    <div class="report-filter-actions">

                        <button type="submit"
                                class="report-btn-primary">
                            Xem báo cáo
                        </button>

                        <a href="${pageContext.request.contextPath}/admin/reports"
                           class="report-btn-reset">
                            Tháng hiện tại
                        </a>

                    </div>

                </div>

            </form>

        </div>

        <!-- SUMMARY -->

        <div class="report-stats">

            <div class="report-stat-card">

                <div class="report-stat-icon revenue-icon">
                    ₫
                </div>

                <div>
                    <span>Doanh thu</span>

                    <h3>
                        <fmt:formatNumber
                            value="${summary.revenue}"
                            type="number"
                            maxFractionDigits="0"/> đ
                    </h3>

                    <small>Đơn hàng hoàn thành</small>
                </div>

            </div>

            <div class="report-stat-card">

                <div class="report-stat-icon order-icon">
                    🛒
                </div>

                <div>
                    <span>Tổng đơn hàng</span>

                    <h3>${summary.totalOrders}</h3>

                    <small>Đơn phát sinh trong kỳ</small>
                </div>

            </div>

            <div class="report-stat-card">

                <div class="report-stat-icon completed-icon">
                    ✓
                </div>

                <div>
                    <span>Đơn hoàn thành</span>

                    <h3>${summary.completedOrders}</h3>

                    <small>Đã hoàn thành</small>
                </div>

            </div>

            <div class="report-stat-card">

                <div class="report-stat-icon cancelled-icon">
                    !
                </div>

                <div>
                    <span>Đơn đã hủy</span>

                    <h3>${summary.cancelledOrders}</h3>

                    <small>Đơn hủy trong kỳ</small>
                </div>

            </div>

            <div class="report-stat-card">

                <div class="report-stat-icon customer-icon">
                    👥
                </div>

                <div>
                    <span>Khách hàng mới</span>

                    <h3>${summary.newCustomers}</h3>

                    <small>Đăng ký trong kỳ</small>
                </div>

            </div>

            <div class="report-stat-card">

                <div class="report-stat-icon product-icon">
                    ☕
                </div>

                <div>
                    <span>Sản phẩm đã bán</span>

                    <h3>${summary.totalSold}</h3>

                    <small>Đơn hoàn thành</small>
                </div>

            </div>

        </div>

        <!-- CHARTS -->

        <div class="report-chart-grid">

            <!-- SALES CHART -->

            <div class="report-chart-card">

                <div class="report-card-header">

                    <div>
                        <h3>Doanh thu theo ngày</h3>
                        <p>Doanh thu đơn hoàn thành trong kỳ.</p>
                    </div>

                </div>

                <div class="report-chart-container">
                    <canvas id="salesChart"></canvas>
                </div>

            </div>

            <!-- ORDER STATUS -->

            <div class="report-chart-card">

                <div class="report-card-header">

                    <div>
                        <h3>Đơn hàng theo trạng thái</h3>
                        <p>Phân loại trạng thái đơn hàng.</p>
                    </div>

                </div>

                <div class="report-chart-container">
                    <canvas id="orderChart"></canvas>
                </div>

            </div>

        </div>

        <!-- TOP PRODUCTS -->

        <div class="report-section-card">

            <div class="report-card-header">

                <div>
                    <h3>Top 10 sản phẩm bán chạy</h3>
                    <p>Sản phẩm được bán nhiều nhất trong kỳ.</p>
                </div>

            </div>

            <div class="report-table-scroll">

                <table class="report-table">

                    <thead>
                        <tr>
                            <th>#</th>
                            <th>Sản phẩm</th>
                            <th>Số lượng bán</th>
                            <th>Doanh thu</th>
                            <th>Biểu đồ</th>
                        </tr>
                    </thead>

                    <tbody>

                        <c:forEach var="p"
                                   items="${topProducts}"
                                   varStatus="st">

                            <tr>

                                <td>${st.index + 1}</td>

                                <td>
                                    <strong>
                                        <c:out value="${p.productName}"/>
                                    </strong>
                                </td>

                                <td>
                                    ${p.quantitySold}
                                </td>

                                <td class="report-money">

                                    <fmt:formatNumber
                                        value="${p.revenue}"
                                        type="number"
                                        maxFractionDigits="0"/> đ

                                </td>

                                <td>

                                    <div class="report-progress">

                                        <div class="report-progress-track">

                                            <div class="report-progress-fill"
                                                 style="width: ${p.percentage}%">
                                            </div>

                                        </div>

                                    </div>

                                </td>

                            </tr>

                        </c:forEach>

                        <c:if test="${empty topProducts}">

                            <tr>
                                <td colspan="5"
                                    class="report-empty">
                                    Chưa có dữ liệu sản phẩm.
                                </td>
                            </tr>

                        </c:if>

                    </tbody>

                </table>

            </div>

        </div>

        <!-- CATEGORY REPORT -->

        <div class="report-section-card">

            <div class="report-card-header">

                <div>
                    <h3>Doanh thu theo danh mục</h3>
                    <p>So sánh doanh thu từng danh mục.</p>
                </div>

            </div>

            <div class="report-table-scroll">

                <table class="report-table">

                    <thead>

                        <tr>
                            <th>Danh mục</th>
                            <th>Số lượng bán</th>
                            <th>Doanh thu</th>
                            <th>Tỷ trọng</th>
                        </tr>

                    </thead>

                    <tbody>

                        <c:forEach var="c"
                                   items="${categories}">

                            <tr>

                                <td>
                                    <strong>
                                        <c:out value="${c.categoryName}"/>
                                    </strong>
                                </td>

                                <td>
                                    ${c.quantitySold}
                                </td>

                                <td class="report-money">

                                    <fmt:formatNumber
                                        value="${c.revenue}"
                                        type="number"
                                        maxFractionDigits="0"/> đ

                                </td>

                                <td>

                                    <div class="report-percentage-cell">

                                        <span>
                                            <fmt:formatNumber
                                                value="${c.percentage}"
                                                maxFractionDigits="1"/>%
                                        </span>

                                        <div class="report-progress-track">

                                            <div class="report-progress-fill"
                                                 style="width: ${c.percentage}%">
                                            </div>

                                        </div>

                                    </div>

                                </td>

                            </tr>

                        </c:forEach>

                        <c:if test="${empty categories}">

                            <tr>
                                <td colspan="4"
                                    class="report-empty">
                                    Chưa có dữ liệu danh mục.
                                </td>
                            </tr>

                        </c:if>

                    </tbody>

                </table>

            </div>

        </div>

    </div>

    <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

</div>

<!-- CHART JAVASCRIPT -->

<script>

    // ===========================
    // DOANH THU THEO NGÀY
    // ===========================

    const salesLabels = [
        <c:forEach var="s" items="${sales}" varStatus="st">
            "${s.label}"${st.last ? '' : ','}
        </c:forEach>
    ];

    const salesValues = [
        <c:forEach var="s" items="${sales}" varStatus="st">
            ${s.revenue}${st.last ? '' : ','}
        </c:forEach>
    ];

    const salesOrderValues = [
        <c:forEach var="s" items="${sales}" varStatus="st">
            ${s.orderCount}${st.last ? '' : ','}
        </c:forEach>
    ];

    const salesCanvas = document.getElementById('salesChart');

    new Chart(salesCanvas, {

        type: 'line',

        data: {
            labels: salesLabels,

            datasets: [
                {
                    label: 'Doanh thu (VNĐ)',
                    data: salesValues,
                    borderWidth: 2,
                    tension: 0.35,
                    fill: false
                }
            ]
        },

        options: {

            responsive: true,

            maintainAspectRatio: false,

            plugins: {
                legend: {
                    display: true
                }
            },

            scales: {
                y: {
                    beginAtZero: true
                }
            }

        }

    });

    // ===========================
    // ĐƠN HÀNG THEO TRẠNG THÁI
    // ===========================

    const orderLabels = [
        <c:forEach var="o"
                   items="${orderStatuses}"
                   varStatus="st">
            "${o.status}"${st.last ? '' : ','}
        </c:forEach>
    ];

    const orderValues = [
        <c:forEach var="o"
                   items="${orderStatuses}"
                   varStatus="st">
            ${o.count}${st.last ? '' : ','}
        </c:forEach>
    ];

    const orderCanvas = document.getElementById('orderChart');

    new Chart(orderCanvas, {

        type: 'doughnut',

        data: {

            labels: orderLabels,

            datasets: [
                {
                    label: 'Đơn hàng',
                    data: orderValues,
                    borderWidth: 1
                }
            ]

        },

        options: {

            responsive: true,

            maintainAspectRatio: false,

            plugins: {
                legend: {
                    position: 'bottom'
                }
            }

        }

    });

</script>

</body>
</html>