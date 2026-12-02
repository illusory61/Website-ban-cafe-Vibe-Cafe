<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Dashboard | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/dashboard.css">

        <script src="https://unpkg.com/lucide@latest/dist/umd/lucide.min.js"></script>
    </head>

    <body class="admin-body">
        <div class="admin-wrapper">

            <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />
            <div class="sidebar-overlay" id="sidebarOverlay"></div>

            <main class="admin-main">
                <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

                <div class="dashboard-content">
                    <div class="dashboard-inner">

                        <!-- PAGE INTRO -->
                        <section class="dashboard-welcome">
                            <div class="welcome-copy">
                                <span class="welcome-eyebrow">VIBE CAFÉ ADMINISTRATION</span>
                                <h1>Chào mừng đến Vibe Café!</h1>
                                <p>Tổng quan hoạt động kinh doanh của cửa hàng.</p>
                            </div>

                            <div class="welcome-date">
                                <i data-lucide="calendar-days"></i>
                                <span>
                                    <fmt:formatDate value="<%= new java.util.Date() %>"
                                                    pattern="EEEE, dd/MM/yyyy"
                                                    />
                                </span>
                            </div>
                        </section>

                        <!-- PRIMARY METRICS -->
                        <section class="dashboard-section" aria-label="Thống kê tổng quan">
                            <div class="dashboard-stats-grid">

                                <article class="dashboard-stat-card">
                                    <div class="stat-card-heading">
                                        <span class="stat-title">Doanh thu</span>
                                        <span class="stat-icon stat-icon-brown">
                                            <i data-lucide="wallet"></i>
                                        </span>
                                    </div>
                                    <div class="stat-value">
                                        <fmt:formatNumber value="${stats.revenue}"
                                                          type="number"
                                                          groupingUsed="true"/> <small>₫</small>
                                    </div>
                                    <p class="stat-caption">Đơn hàng hoàn thành</p>
                                </article>

                                <article class="dashboard-stat-card">
                                    <div class="stat-card-heading">
                                        <span class="stat-title">Đơn hàng</span>
                                        <span class="stat-icon stat-icon-orange">
                                            <i data-lucide="shopping-bag"></i>
                                        </span>
                                    </div>
                                    <div class="stat-value">
                                        <c:out value="${stats.totalOrders}" />
                                    </div>
                                    <p class="stat-caption">Tổng đơn hàng</p>
                                </article>

                                <article class="dashboard-stat-card">
                                    <div class="stat-card-heading">
                                        <span class="stat-title">Sản phẩm</span>
                                        <span class="stat-icon stat-icon-blue">
                                            <i data-lucide="package"></i>
                                        </span>
                                    </div>
                                    <div class="stat-value">
                                        <c:out value="${stats.totalProducts}" />
                                    </div>
                                    <p class="stat-caption">Tổng sản phẩm</p>
                                </article>

                                <article class="dashboard-stat-card">
                                    <div class="stat-card-heading">
                                        <span class="stat-title">Khách hàng</span>
                                        <span class="stat-icon stat-icon-green">
                                            <i data-lucide="users"></i>
                                        </span>
                                    </div>
                                    <div class="stat-value">
                                        <c:out value="${stats.totalCustomers}" />
                                    </div>
                                    <p class="stat-caption">Tổng khách hàng</p>
                                </article>

                            </div>
                        </section>

                        <!-- OPERATIONAL ALERTS -->
                        <section class="dashboard-alert-grid" aria-label="Thông tin cần chú ý">
                            <article class="dashboard-alert-card">
                                <span class="alert-icon alert-icon-neutral">
                                    <i data-lucide="clock-3"></i>
                                </span>
                                <div class="alert-content">
                                    <p>Đơn hàng chờ xử lý</p>
                                    <strong><c:out value="${stats.pendingOrders}" /></strong>
                                </div>
                                <a href="${pageContext.request.contextPath}/admin/orders"
                                   class="alert-link" aria-label="Xem đơn hàng">
                                    <i data-lucide="arrow-up-right"></i>
                                </a>
                            </article>

                            <article class="dashboard-alert-card">
                                <span class="alert-icon alert-icon-warning">
                                    <i data-lucide="alert-triangle"></i>
                                </span>
                                <div class="alert-content">
                                    <p>Sản phẩm có tồn kho thấp</p>
                                    <strong><c:out value="${stats.lowStockProducts}" /></strong>
                                </div>
                                <a href="${pageContext.request.contextPath}/admin/inventory"
                                   class="alert-link" aria-label="Kiểm tra tồn kho">
                                    <i data-lucide="arrow-up-right"></i>
                                </a>
                            </article>
                        </section>

                        <!-- QUICK ACCESS -->
                        <section class="dashboard-section quick-section">
                            <div class="dashboard-section-heading">
                                <div>
                                    <h2>Quản lý nhanh</h2>
                                    <p>Truy cập nhanh các chức năng quản trị thường dùng.</p>
                                </div>
                            </div>

                            <div class="dashboard-quick-grid">
                                <a href="${pageContext.request.contextPath}/admin/products"
                                   class="dashboard-quick-card">
                                    <span class="quick-card-icon">
                                        <i data-lucide="package"></i>
                                    </span>
                                    <span class="quick-card-copy">
                                        <strong>Sản phẩm</strong>
                                        <small>Quản lý danh sách sản phẩm</small>
                                    </span>
                                    <i data-lucide="arrow-up-right" class="quick-card-arrow"></i>
                                </a>

                                <a href="${pageContext.request.contextPath}/admin/orders"
                                   class="dashboard-quick-card">
                                    <span class="quick-card-icon">
                                        <i data-lucide="shopping-cart"></i>
                                    </span>
                                    <span class="quick-card-copy">
                                        <strong>Đơn hàng</strong>
                                        <small>Quản lý và xử lý đơn hàng</small>
                                    </span>
                                    <i data-lucide="arrow-up-right" class="quick-card-arrow"></i>
                                </a>

                                <a href="${pageContext.request.contextPath}/admin/inventory"
                                   class="dashboard-quick-card">
                                    <span class="quick-card-icon">
                                        <i data-lucide="warehouse"></i>
                                    </span>
                                    <span class="quick-card-copy">
                                        <strong>Kho hàng</strong>
                                        <small>Kiểm tra số lượng tồn kho</small>
                                    </span>
                                    <i data-lucide="arrow-up-right" class="quick-card-arrow"></i>
                                </a>

                                <a href="${pageContext.request.contextPath}/admin/users"
                                   class="dashboard-quick-card">
                                    <span class="quick-card-icon">
                                        <i data-lucide="users"></i>
                                    </span>
                                    <span class="quick-card-copy">
                                        <strong>Khách hàng</strong>
                                        <small>Quản lý tài khoản khách hàng</small>
                                    </span>
                                    <i data-lucide="arrow-up-right" class="quick-card-arrow"></i>
                                </a>
                            </div>
                        </section>

                        <!-- SYSTEM OVERVIEW -->
                        <section class="dashboard-panel">
                            <div class="dashboard-section-heading panel-title-row">
                                <div>
                                    <h2>Hoạt động hệ thống</h2>
                                    <p>Tình trạng tổng quan các khu vực quản trị.</p>
                                </div>
                                <span class="system-status">
                                    <span class="status-dot"></span>
                                    Tổng quan
                                </span>
                            </div>

                            <div class="dashboard-activity-grid">
                                <article class="dashboard-activity-item">
                                    <span class="activity-icon">
                                        <i data-lucide="shopping-cart"></i>
                                    </span>
                                    <div>
                                        <h3>Quản lý đơn hàng</h3>
                                        <p>
                                            Hiện có <strong><c:out value="${stats.pendingOrders}" /></strong>
                                            đơn hàng đang chờ xử lý.
                                        </p>
                                    </div>
                                </article>

                                <article class="dashboard-activity-item">
                                    <span class="activity-icon">
                                        <i data-lucide="package"></i>
                                    </span>
                                    <div>
                                        <h3>Quản lý sản phẩm</h3>
                                        <p>
                                            Hệ thống hiện có <strong><c:out value="${stats.totalProducts}" /></strong>
                                            sản phẩm.
                                        </p>
                                    </div>
                                </article>

                                <article class="dashboard-activity-item">
                                    <span class="activity-icon activity-icon-warning">
                                        <i data-lucide="warehouse"></i>
                                    </span>
                                    <div>
                                        <h3>Kiểm soát kho</h3>
                                        <p>
                                            Có <strong><c:out value="${stats.lowStockProducts}" /></strong>
                                            sản phẩm có tồn kho thấp.
                                        </p>
                                    </div>
                                </article>
                            </div>
                        </section>

                    </div>
                </div>

                <jsp:include page="/WEB-INF/views/layout/footer.jsp" />
            </main>
        </div>

        <script src="${pageContext.request.contextPath}/assets/js/admin.js"></script>
        <script>
            if (window.lucide) {
                window.lucide.createIcons();
            }
        </script>
    </body>
</html>
