<%-- 
    Document   : list
    Created on : Nov 30, 2026, 5:44:06 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Quản lý thanh toán | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/payment-admin.css">
    </head>

    <body>

        <div class="admin-layout">

            <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

            <div class="admin-main">

                <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

                <main class="payment-content">

                    <div class="page-header">
                        <div>
                            <h1>Quản lý thanh toán</h1>
                            <p>Quản lý các giao dịch thanh toán đơn hàng.</p>
                        </div>
                    </div>

                    <div class="payment-stats">

                        <div class="stat-card">
                            <span>Chờ thanh toán</span>
                            <h2>${pending}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Đã thanh toán</span>
                            <h2>${paid}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Thất bại</span>
                            <h2>${failed}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Đã hoàn tiền</span>
                            <h2>${refunded}</h2>
                        </div>

                    </div>

                    <section class="payment-panel">

                        <form method="GET"
                              action="${pageContext.request.contextPath}/admin/payments"
                              class="filter-form">

                            <input type="text"
                                   name="keyword"
                                   value="<c:out value='${keyword}'/>"
                                   placeholder="Mã đơn, giao dịch, khách hàng">

                            <select name="status">

                                <option value="">Tất cả trạng thái</option>

                                <option value="PENDING"
                                        ${status == 'PENDING' ? 'selected' : ''}>
                                    Chờ thanh toán
                                </option>

                                <option value="PAID"
                                        ${status == 'PAID' ? 'selected' : ''}>
                                    Đã thanh toán
                                </option>

                                <option value="FAILED"
                                        ${status == 'FAILED' ? 'selected' : ''}>
                                    Thất bại
                                </option>

                                <option value="REFUNDED"
                                        ${status == 'REFUNDED' ? 'selected' : ''}>
                                    Đã hoàn tiền
                                </option>

                            </select>

                            <button class="btn-primary" type="submit">
                                Tìm kiếm
                            </button>

                            <a class="btn-secondary"
                               href="${pageContext.request.contextPath}/admin/payments">
                                Làm mới
                            </a>

                        </form>

                    </section>

                    <section class="payment-panel">

                        <div class="table-responsive">

                            <table class="payment-table">

                                <thead>
                                    <tr>
                                        <th>Mã đơn</th>
                                        <th>Khách hàng</th>
                                        <th>Phương thức</th>
                                        <th>Mã giao dịch</th>
                                        <th>Số tiền</th>
                                        <th>Trạng thái</th>
                                        <th>Ngày thanh toán</th>
                                        <th>Thao tác</th>
                                    </tr>
                                </thead>

                                <tbody>

                                    <c:choose>

                                        <c:when test="${empty payments}">

                                            <tr>
                                                <td colspan="8" class="empty-row">
                                                    Không có giao dịch.
                                                </td>
                                            </tr>

                                        </c:when>

                                        <c:otherwise>

                                            <c:forEach var="p" items="${payments}">

                                                <tr>

                                                    <td>
                                                        <strong>
                                                            <c:out value="${p.orderCode}"/>
                                                        </strong>
                                                    </td>

                                                    <td>
                                                        <c:out value="${p.recipientName}"/>
                                                    </td>

                                                    <td>
                                                        <c:out value="${p.paymentMethod}"/>
                                                    </td>

                                                    <td>
                                                        <c:out value="${p.transactionCode}"/>
                                                    </td>

                                                    <td class="money">

                                                        <fmt:formatNumber
                                                            value="${p.amount}"
                                                            type="number"
                                                            groupingUsed="true"/>
                                                        ₫

                                                    </td>

                                                    <td>

                                                        <span class="payment-status
                                                              ${p.status == 'PAID' ? 'paid' :
                                                                p.status == 'PENDING' ? 'pending' :
                                                                p.status == 'FAILED' ? 'failed' :
                                                                'refunded'}">

                                                            <c:out value="${p.status}"/>

                                                        </span>

                                                    </td>

                                                    <td>

                                                        <fmt:formatDate
                                                            value="${p.paidAt}"
                                                            pattern="dd/MM/yyyy HH:mm"/>

                                                    </td>

                                                    <td>

                                                        <a class="btn-view"
                                                           href="${pageContext.request.contextPath}/admin/payments?action=detail&id=${p.id}">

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

                        <c:if test="${totalPages > 1}">

                            <div class="pagination">

                                <c:forEach begin="1"
                                           end="${totalPages}"
                                           var="p">

                                    <a class="${p == page ? 'active' : ''}"
                                       href="${pageContext.request.contextPath}/admin/payments?keyword=${keyword}&status=${status}&page=${p}">

                                        ${p}

                                    </a>

                                </c:forEach>

                            </div>

                        </c:if>

                    </section>

                </main>

                <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

            </div>

        </div>

    </body>
</html>
