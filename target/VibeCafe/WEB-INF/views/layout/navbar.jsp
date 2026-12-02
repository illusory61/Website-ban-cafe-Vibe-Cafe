<%-- 
    Document   : navbar
    Created on : Nov 29, 2026, 11:58:49 PM
    Author     : Admin
--%>


<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<header class="admin-navbar">

    <!-- LEFT -->
    <div class="navbar-left">

        <button type="button"
                class="navbar-icon-btn sidebar-toggle"
                id="sidebarToggle"
                aria-label="Mở hoặc đóng sidebar"
                title="Mở hoặc đóng sidebar">

            <i data-lucide="menu"></i>
        </button>

        <div class="navbar-breadcrumb">
            <span class="breadcrumb-home">
                Vibe Café
            </span>

            <i data-lucide="chevron-right"></i>

            <span class="breadcrumb-current" id="pageTitle">
                Admin
            </span>
        </div>

    </div>

    <!-- RIGHT -->
    <div class="navbar-right">

        <!-- SEARCH -->
        <div class="navbar-search">

            <i data-lucide="search"></i>

            <input type="text"
                   id="adminSearch"
                   placeholder="Tìm kiếm..."
                   autocomplete="off">

        </div>

        <!-- NOTIFICATION -->
        <button type="button"
                class="navbar-icon-btn notification-btn"
                title="Thông báo"
                aria-label="Thông báo">

            <i data-lucide="bell"></i>

        </button>

        <!-- USER -->
        <div class="navbar-user" id="navbarUser">

            <button type="button"
                    class="navbar-user-btn"
                    id="userDropdownToggle"
                    aria-expanded="false"
                    aria-haspopup="true">

                <div class="navbar-avatar">

                    <i data-lucide="user-round"></i>

                </div>

                <div class="navbar-user-info">

                    <span class="navbar-user-name">
                        <c:choose>
                            <c:when test="${not empty sessionScope.authUser.fullName}">
                                <c:out value="${sessionScope.authUser.fullName}"/>
                            </c:when>

                            <c:otherwise>
                                Quản trị viên
                            </c:otherwise>
                        </c:choose>
                    </span>

                    <span class="navbar-user-role">
                        Quản trị hệ thống
                    </span>

                </div>

                <i data-lucide="chevron-down"
                   class="user-chevron"></i>

            </button>

            <!-- DROPDOWN -->
            <div class="user-dropdown" id="userDropdown">

                <div class="dropdown-header">

                    <div class="dropdown-avatar">
                        <i data-lucide="user-round"></i>
                    </div>

                    <div>
                        <strong>
                            <c:choose>
                                <c:when test="${not empty sessionScope.authUser.fullName}">
                                    <c:out value="${sessionScope.authUser.fullName}"/>
                                </c:when>

                                <c:otherwise>
                                    Quản trị viên
                                </c:otherwise>
                            </c:choose>
                        </strong>

                        <span>Admin</span>
                    </div>

                </div>

                <div class="dropdown-divider"></div>

                <a href="${pageContext.request.contextPath}/admin/settings"
                   class="dropdown-item">

                    <i data-lucide="settings"></i>

                    <span>Cài đặt hệ thống</span>

                </a>

                <div class="dropdown-divider"></div>

                <a href="${pageContext.request.contextPath}/logout"
                   class="dropdown-item dropdown-logout"
                   data-confirm="Bạn có chắc chắn muốn đăng xuất?">

                    <i data-lucide="log-out"></i>

                    <span>Đăng xuất</span>

                </a>

            </div>

        </div>

    </div>

</header>
                   