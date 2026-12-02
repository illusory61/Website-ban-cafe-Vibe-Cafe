<%-- 
    Document   : sidebar
    Created on : Nov 29, 2026, 9:55:51 PM
    Author     : Admin
--%>



<%@ page contentType="text/html;charset=UTF-8" %>

<aside class="admin-sidebar" id="adminSidebar">

    <!-- BRAND / LOGO -->
    <a class="sidebar-logo" href="${pageContext.request.contextPath}/admin/dashboard" aria-label="Vibe Café Admin">
        <span class="logo-icon" aria-hidden="true">
            <i data-lucide="coffee"></i>
        </span>

        <span class="logo-text">
            <strong class="logo-title">Vibe Café</strong>
            <small class="logo-subtitle">ADMIN PANEL</small>
        </span>
    </a>

    <!-- MENU -->
    <nav class="sidebar-menu">

        <!-- TỔNG QUAN -->
        <div class="menu-section">
            <span class="menu-section-title">Tổng quan</span>

            <ul>
                <li>
                    <a href="${pageContext.request.contextPath}/admin/dashboard">
                        <i data-lucide="layout-dashboard"></i>
                        <span>Dashboard</span>
                    </a>
                </li>
            </ul>
        </div>

        <!-- QUẢN LÝ SẢN PHẨM -->
        <div class="menu-section">
            <span class="menu-section-title">Quản lý sản phẩm</span>

            <ul>
                <li>
                    <a href="${pageContext.request.contextPath}/admin/categories">
                        <i data-lucide="layers"></i>
                        <span>Danh mục</span>
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/admin/brands">
                        <i data-lucide="badge"></i>
                        <span>Thương hiệu</span>
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/admin/products">
                        <i data-lucide="coffee"></i>
                        <span>Sản phẩm</span>
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/admin/inventory">
                        <i data-lucide="boxes"></i>
                        <span>Kho hàng</span>
                    </a>
                </li>
            </ul>
        </div>

        <!-- QUẢN LÝ BÁN HÀNG -->
        <div class="menu-section">
            <span class="menu-section-title">Quản lý bán hàng</span>

            <ul>
                <li>
                    <a href="${pageContext.request.contextPath}/admin/orders">
                        <i data-lucide="shopping-cart"></i>
                        <span>Đơn hàng</span>
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/admin/payments">
                        <i data-lucide="wallet"></i>
                        <span>Thanh toán</span>
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/admin/shipments">
                        <i data-lucide="truck"></i>
                        <span>Vận chuyển</span>
                    </a>
                </li>
            </ul>
        </div>

        <!-- KHÁCH HÀNG -->
        <div class="menu-section">
            <span class="menu-section-title">Khách hàng</span>

            <ul>
                <li>
                    <a href="${pageContext.request.contextPath}/admin/customers">
                        <i data-lucide="users"></i>
                        <span>Khách hàng</span>
                    </a>
                </li>
            </ul>
        </div>

        <!-- THỐNG KÊ -->
        <div class="menu-section">
            <span class="menu-section-title">Thống kê</span>

            <ul>
                <li>
                    <a href="${pageContext.request.contextPath}/admin/reports">
                        <i data-lucide="chart-no-axes-combined"></i>
                        <span>Báo cáo thống kê</span>
                    </a>
                </li>
            </ul>
        </div>

        <!-- HỆ THỐNG -->
        <div class="menu-section">
            <span class="menu-section-title">Hệ thống</span>

            <ul>
                <li>
                    <a href="${pageContext.request.contextPath}/admin/settings">
                        <i data-lucide="settings"></i>
                        <span>Cài đặt hệ thống</span>
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/admin/permissions?roleId=2">
                        <i data-lucide="shield-check"></i>
                        <span>Phân quyền</span>
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/admin/activity-logs">
                        <i data-lucide="clipboard-list"></i>
                        <span>Nhật ký hoạt động</span>
                    </a>
                </li>
            </ul>
        </div>

    </nav>

</aside>
                        