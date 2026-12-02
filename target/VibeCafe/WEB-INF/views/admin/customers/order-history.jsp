<%-- 
    Document   : order-history
    Created on : Nov 30, 2026, 6:04:09 PM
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
        <title>Lịch sử mua hàng | Vibe Café</title>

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
                        <h1>Lịch sử mua hàng</h1>
                        <p>Danh sách đơn hàng của khách hàng.</p>
                    </div>

                    <a href="${pageContext.request.contextPath}/admin/customers?action=detail&id=${customer.id}"
                       class="customer-btn-reset">
                        ← Chi tiết khách hàng
                    </a>
                </div>

                <!-- CUSTOMER INFO -->

                <div class="customer-history-profile">

                    <div>
                        <strong>
                            <c:out value="${customer.fullName}"/>
                        </strong>

                        <p>
                        <c:out value="${customer.email}"/>
                        </p>

                        <p>
                        <c:out value="${customer.phone}"/>
                        </p>
                    </div>

                    <div class="customer-history-summary">
                        <span>Tổng đơn: ${customer.totalOrders}</span>

                        <strong>
                            <fmt:formatNumber
                                value="${customer.totalSpent}"
                                type="number"
                                maxFractionDigits="0"/> đ
                        </strong>
                    </div>

                </div>

                <!-- ORDER TABLE -->

                <div class="customer-table-card">

                    <div class="customer-table-header">
                        <h3>Danh sách đơn hàng</h3>
                        <span>${customer.totalOrders} đơn hàng</span>
                    </div>

                    <div class="customer-table-scroll">

                        <table class="customer-table">

                            <thead>
                                <tr>
                                    <th>Mã đơn</th>
                                    <th>Ngày đặt</th>
                                    <th>Tổng tiền</th>
                                    <th>Trạng thái</th>
                                    <th>Thao tác</th>
                                </tr>
                            </thead>

                            <tbody>

                            <c:forEach var="o" items="${orders}">

                                <tr>

                                    <td>
                                        <strong>
                                            <c:out value="${o.orderCode}"/>
                                        </strong>
                                    </td>

                                    <td>
                                <fmt:formatDate
                                    value="${o.createdAt}"
                                    pattern="dd/MM/yyyy HH:mm"/>
                                </td>

                                <td class="customer-money">
                                <fmt:formatNumber
                                    value="${o.totalAmount}"
                                    type="number"
                                    maxFractionDigits="0"/> đ
                                </td>

                                <td>
                                    <span class="customer-badge order-status">
                                        <c:out value="${o.status}"/>
                                    </span>
                                </td>

                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/orders?action=detail&id=${o.id}"
                                       class="customer-action detail">
                                        Chi tiết
                                    </a>
                                </td>

                                </tr>

                            </c:forEach>

                            <c:if test="${empty orders}">
                                <tr>
                                    <td colspan="5"
                                        class="customer-empty">
                                        Khách hàng chưa có đơn hàng.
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

    </body>
</html>