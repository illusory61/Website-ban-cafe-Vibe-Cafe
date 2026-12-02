<%-- 
    Document   : list
    Created on : Nov 30, 2026, 4:59:34 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport"
              content="width=device-width, initial-scale=1.0">

        <title>Quản lý đơn hàng | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/order-admin.css">
    </head>

    <body>

        <div class="admin-layout">

            <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

            <div class="admin-main">

                <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

                <main class="order-content">

                    <div class="page-header">
                        <div>
                            <h1>Quản lý đơn hàng</h1>
                            <p>Quản lý, theo dõi và xử lý đơn hàng Vibe Café.</p>
                        </div>
                    </div>

                    <!-- STATISTICS -->

                    <div class="order-stats">

                        <div class="stat-card">
                            <span>Tổng đơn hàng</span>
                            <h2>${totalOrders}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Chờ xác nhận</span>
                            <h2>${pending}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Đã xác nhận</span>
                            <h2>${confirmed}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Đang xử lý</span>
                            <h2>${processing}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Đang giao</span>
                            <h2>${shipping}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Đã hoàn thành</span>
                            <h2>${completed}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Đã hủy</span>
                            <h2>${cancelled}</h2>
                        </div>

                        <div class="stat-card revenue-card">
                            <span>Doanh thu hoàn thành</span>

                            <h2>
                                <fmt:formatNumber
                                    value="${revenue}"
                                    type="number"
                                    groupingUsed="true"/>
                                ₫
                            </h2>
                        </div>

                    </div>

                    <!-- SEARCH -->

                    <div class="order-panel">

                        <form method="GET"
                              action="${pageContext.request.contextPath}/admin/orders"
                              class="filter-form">

                            <div class="search-box">

                                <input type="text"
                                       name="keyword"
                                       value="<c:out value='${keyword}'/>"
                                       placeholder="Mã đơn, tên khách, email, SĐT">

                            </div>

                            <select name="status">

                                <option value="">Tất cả trạng thái</option>

                                <option value="PENDING"
                                        ${status == 'PENDING' ? 'selected' : ''}>
                                    Chờ xác nhận
                                </option>

                                <option value="CONFIRMED"
                                        ${status == 'CONFIRMED' ? 'selected' : ''}>
                                    Đã xác nhận
                                </option>

                                <option value="PROCESSING"
                                        ${status == 'PROCESSING' ? 'selected' : ''}>
                                    Đang xử lý
                                </option>

                                <option value="SHIPPING"
                                        ${status == 'SHIPPING' ? 'selected' : ''}>
                                    Đang giao
                                </option>

                                <option value="COMPLETED"
                                        ${status == 'COMPLETED' ? 'selected' : ''}>
                                    Hoàn thành
                                </option>

                                <option value="CANCELLED"
                                        ${status == 'CANCELLED' ? 'selected' : ''}>
                                    Đã hủy
                                </option>

                            </select>

                            <button class="btn-primary" type="submit">
                                Tìm kiếm
                            </button>

                            <a class="btn-secondary"
                               href="${pageContext.request.contextPath}/admin/orders">
                                Làm mới
                            </a>

                        </form>

                    </div>

                    <!-- TABLE -->

                    <div class="order-panel">

                        <div class="table-responsive">

                            <table class="order-table">

                                <thead>
                                    <tr>
                                        <th>Mã đơn</th>
                                        <th>Khách hàng</th>
                                        <th>Liên hệ</th>
                                        <th>Ngày đặt</th>
                                        <th>Thanh toán</th>
                                        <th>Tổng tiền</th>
                                        <th>Trạng thái</th>
                                        <th>Thao tác</th>
                                    </tr>
                                </thead>

                                <tbody>

                                    <c:choose>

                                        <c:when test="${empty orders}">

                                            <tr>
                                                <td colspan="8" class="empty-row">
                                                    Không tìm thấy đơn hàng.
                                                </td>
                                            </tr>

                                        </c:when>

                                        <c:otherwise>

                                            <c:forEach var="o" items="${orders}">

                                                <tr>

                                                    <td>
                                                        <strong>
                                                            <c:out value="${o.orderCode}"/>
                                                        </strong>
                                                    </td>

                                                    <td>
                                                        <c:out value="${o.recipientName}"/>
                                                    </td>

                                                    <td>
                                                        <c:out value="${o.phone}"/>

                                                        <div class="sub-text">
                                                            <c:out value="${o.customerEmail}"/>
                                                        </div>
                                                    </td>

                                                    <td>
                                                        <fmt:formatDate
                                                            value="${o.createdAt}"
                                                            pattern="dd/MM/yyyy HH:mm"/>
                                                    </td>

                                                    <td>
                                                        <c:out value="${o.paymentMethod}"/>

                                                        <div class="sub-text">
                                                            <c:out value="${o.paymentStatus}"/>
                                                        </div>
                                                    </td>

                                                    <td class="money">

                                                        <fmt:formatNumber
                                                            value="${o.totalAmount}"
                                                            type="number"
                                                            groupingUsed="true"/>
                                                        ₫

                                                    </td>

                                                    <td>

                                                        <span class="status-badge
                                                              ${o.status == 'PENDING' ? 'status-pending' :
                                                                o.status == 'CONFIRMED' ? 'status-confirmed' :
                                                                o.status == 'PROCESSING' ? 'status-processing' :
                                                                o.status == 'SHIPPING' ? 'status-shipping' :
                                                                o.status == 'COMPLETED' ? 'status-completed' :
                                                                'status-cancelled'}">

                                                            <c:choose>

                                                                <c:when test="${o.status == 'PENDING'}">
                                                                    Chờ xác nhận
                                                                </c:when>

                                                                <c:when test="${o.status == 'CONFIRMED'}">
                                                                    Đã xác nhận
                                                                </c:when>

                                                                <c:when test="${o.status == 'PROCESSING'}">
                                                                    Đang xử lý
                                                                </c:when>

                                                                <c:when test="${o.status == 'SHIPPING'}">
                                                                    Đang giao
                                                                </c:when>

                                                                <c:when test="${o.status == 'COMPLETED'}">
                                                                    Hoàn thành
                                                                </c:when>

                                                                <c:when test="${o.status == 'CANCELLED'}">
                                                                    Đã hủy
                                                                </c:when>

                                                                <c:otherwise>
                                                                    <c:out value="${o.status}"/>
                                                                </c:otherwise>

                                                            </c:choose>

                                                        </span>

                                                    </td>

                                                    <td>

                                                        <a class="btn-view"
                                                           href="${pageContext.request.contextPath}/admin/orders?action=detail&id=${o.id}">
                                                            Chi tiết
                                                        </a>

                                                    </td>

                                                </tr>

                                            </c:forEach>

                                        </c:otherwise>

                                    </c:choose>

                                </tbody>

                            </table>

                        </div>

                        <!-- PAGINATION -->

                        <c:if test="${totalPages > 1}">

                            <div class="pagination">

                                <c:if test="${page > 1}">

                                    <a href="${pageContext.request.contextPath}/admin/orders?keyword=${keyword}&status=${status}&page=${page-1}">
                                        &laquo;
                                    </a>

                                </c:if>

                                <c:forEach begin="1"
                                           end="${totalPages}"
                                           var="p">

                                    <a class="${p == page ? 'active' : ''}"
                                       href="${pageContext.request.contextPath}/admin/orders?keyword=${keyword}&status=${status}&page=${p}">

                                        ${p}

                                    </a>

                                </c:forEach>

                                <c:if test="${page < totalPages}">

                                    <a href="${pageContext.request.contextPath}/admin/orders?keyword=${keyword}&status=${status}&page=${page+1}">
                                        &raquo;
                                    </a>

                                </c:if>

                            </div>

                        </c:if>

                    </div>

                </main>

                <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

            </div>

        </div>

    </body>
</html>