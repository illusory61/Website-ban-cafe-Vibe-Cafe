<%-- 
    Document   : list
    Created on : Nov 30, 2026, 6:03:16 PM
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
        <title>Quản lý khách hàng | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/customer-admin.css">
    </head>
    <body>

        <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

        <div class="admin-main">

            <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

            <div class="customer-page">

                <div class="customer-header">
                    <div>
                        <h1>Quản lý khách hàng</h1>
                        <p>Quản lý thông tin và hoạt động khách hàng.</p>
                    </div>
                </div>

                <!-- THỐNG KÊ -->

                <div class="customer-stats">

                    <div class="customer-stat-card">
                        <div class="customer-stat-icon">👥</div>
                        <div>
                            <span>Tổng khách hàng</span>
                            <h3>${totalCustomers}</h3>
                        </div>
                    </div>

                    <div class="customer-stat-card">
                        <div class="customer-stat-icon">✓</div>
                        <div>
                            <span>Đang hoạt động</span>
                            <h3>${activeCustomers}</h3>
                        </div>
                    </div>

                    <div class="customer-stat-card">
                        <div class="customer-stat-icon">🔒</div>
                        <div>
                            <span>Đã khóa</span>
                            <h3>${lockedCustomers}</h3>
                        </div>
                    </div>

                </div>

                <!-- SEARCH -->

                <div class="customer-filter-card">

                    <form method="get"
                          action="${pageContext.request.contextPath}/admin/customers">

                        <div class="customer-search-group">

                            <input type="text"
                                   name="keyword"
                                   value="${keyword}"
                                   placeholder="Tên, email hoặc số điện thoại...">

                            <select name="status">
                                <option value="ALL"
                                        ${status == 'ALL' ? 'selected' : ''}>
                                    Tất cả trạng thái
                                </option>

                                <option value="ACTIVE"
                                        ${status == 'ACTIVE' ? 'selected' : ''}>
                                    Hoạt động
                                </option>

                                <option value="LOCKED"
                                        ${status == 'LOCKED' ? 'selected' : ''}>
                                    Đã khóa
                                </option>
                            </select>

                            <button type="submit" class="customer-btn-primary">
                                Tìm kiếm
                            </button>

                            <a href="${pageContext.request.contextPath}/admin/customers"
                               class="customer-btn-reset">
                                Làm mới
                            </a>

                        </div>

                    </form>

                </div>

                <!-- TABLE -->

                <div class="customer-table-card">

                    <div class="customer-table-header">
                        <h3>Danh sách khách hàng</h3>
                        <span>${totalRecords} khách hàng</span>
                    </div>

                    <div class="customer-table-scroll">

                        <table class="customer-table">

                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Khách hàng</th>
                                    <th>Liên hệ</th>
                                    <th>Ngày đăng ký</th>
                                    <th>Đơn hàng</th>
                                    <th>Tổng chi tiêu</th>
                                    <th>Trạng thái</th>
                                    <th>Thao tác</th>
                                </tr>
                            </thead>

                            <tbody>

                                <c:forEach var="c" items="${customers}">

                                    <tr>

                                        <td>#${c.id}</td>

                                        <td>
                                            <div class="customer-name-cell">
                                                <div class="customer-avatar">
                                                    <c:out value="${c.fullName}"/>
                                                </div>

                                                <div>
                                                    <strong>
                                                        <c:out value="${c.fullName}"/>
                                                    </strong>
                                                    <small>ID: ${c.id}</small>
                                                </div>
                                            </div>
                                        </td>

                                        <td>
                                            <div class="customer-contact">
                                                <span>
                                                    <c:out value="${c.email}"/>
                                                </span>
                                                <span>
                                                    <c:out value="${c.phone}"/>
                                                </span>
                                            </div>
                                        </td>

                                        <td>
                                            <fmt:formatDate
                                                value="${c.createdAt}"
                                                pattern="dd/MM/yyyy"/>
                                        </td>

                                        <td>
                                            <span class="customer-order-count">
                                                ${c.totalOrders}
                                            </span>
                                        </td>

                                        <td class="customer-money">
                                            <fmt:formatNumber
                                                value="${c.totalSpent}"
                                                type="number"
                                                maxFractionDigits="0"/> đ
                                        </td>

                                        <td>

                                            <c:choose>
                                                <c:when test="${c.status == 'ACTIVE'}">
                                                    <span class="customer-badge active">
                                                        Hoạt động
                                                    </span>
                                                </c:when>

                                                <c:otherwise>
                                                    <span class="customer-badge locked">
                                                        Đã khóa
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>

                                        </td>

                                        <td>

                                            <div class="customer-actions">

                                                <a class="customer-action detail"
                                                   title="Chi tiết"
                                                   href="${pageContext.request.contextPath}/admin/customers?action=detail&id=${c.id}">
                                                    Xem
                                                </a>

                                                <a class="customer-action history"
                                                   title="Lịch sử đơn hàng"
                                                   href="${pageContext.request.contextPath}/admin/customers?action=history&id=${c.id}">
                                                    Đơn
                                                </a>

                                            </div>

                                        </td>

                                    </tr>

                                </c:forEach>

                                <c:if test="${empty customers}">
                                    <tr>
                                        <td colspan="8" class="customer-empty">
                                            Không tìm thấy khách hàng.
                                        </td>
                                    </tr>
                                </c:if>

                            </tbody>

                        </table>

                    </div>

                    <!-- PAGINATION -->

                    <c:if test="${totalPages > 1}">

                        <div class="customer-pagination">

                            <c:if test="${page > 1}">
                                <a href="${pageContext.request.contextPath}/admin/customers?keyword=${keyword}&status=${status}&page=${page-1}">
                                    &laquo; Trước
                                </a>
                            </c:if>

                            <c:forEach var="p" begin="1" end="${totalPages}">

                                <a href="${pageContext.request.contextPath}/admin/customers?keyword=${keyword}&status=${status}&page=${p}"
                                   class="${p == page ? 'current' : ''}">
                                    ${p}
                                </a>

                            </c:forEach>

                            <c:if test="${page < totalPages}">
                                <a href="${pageContext.request.contextPath}/admin/customers?keyword=${keyword}&status=${status}&page=${page+1}">
                                    Sau &raquo;
                                </a>
                            </c:if>

                        </div>

                    </c:if>

                </div>

            </div>

            <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

        </div>

    </body>
</html>