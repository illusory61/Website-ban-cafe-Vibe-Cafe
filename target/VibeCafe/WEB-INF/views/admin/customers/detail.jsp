<%-- 
    Document   : detail
    Created on : Nov 30, 2026, 6:03:36 PM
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
        <title>Chi tiết khách hàng | Vibe Café</title>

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
                        <h1>Chi tiết khách hàng</h1>
                        <p>Thông tin hồ sơ khách hàng.</p>
                    </div>

                    <a href="${pageContext.request.contextPath}/admin/customers"
                       class="customer-btn-reset">
                        ← Quay lại
                    </a>
                </div>

                <c:if test="${param.result == 'success'}">
                    <div class="customer-alert success">
                        Cập nhật trạng thái tài khoản thành công.
                    </div>
                </c:if>

                <c:if test="${param.result == 'error'}">
                    <div class="customer-alert error">
                        Cập nhật trạng thái thất bại.
                    </div>
                </c:if>

                <!-- PROFILE -->

                <div class="customer-detail-card">

                    <div class="customer-profile">

                        <div class="customer-profile-avatar">
                            <c:out value="${customer.fullName}"/>
                        </div>

                        <div class="customer-profile-info">

                            <h2>
                                <c:out value="${customer.fullName}"/>
                            </h2>

                            <p>Khách hàng #${customer.id}</p>

                            <c:choose>
                                <c:when test="${customer.status == 'ACTIVE'}">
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

                        </div>

                    </div>

                    <div class="customer-detail-grid">

                        <div class="customer-detail-item">
                            <label>Email</label>
                            <p>
                            <c:out value="${customer.email}"/>
                            </p>
                        </div>

                        <div class="customer-detail-item">
                            <label>Số điện thoại</label>
                            <p>
                            <c:out value="${customer.phone}"/>
                            </p>
                        </div>

                        <div class="customer-detail-item">
                            <label>Ngày đăng ký</label>
                            <p>
                            <fmt:formatDate
                                value="${customer.createdAt}"
                                pattern="dd/MM/yyyy HH:mm"/>
                            </p>
                        </div>

                        <div class="customer-detail-item">
                            <label>ID khách hàng</label>
                            <p>#${customer.id}</p>
                        </div>

                    </div>

                </div>

                <!-- STATISTICS -->

                <div class="customer-stats">

                    <div class="customer-stat-card">
                        <div class="customer-stat-icon">🛒</div>
                        <div>
                            <span>Tổng đơn hàng</span>
                            <h3>${customer.totalOrders}</h3>
                        </div>
                    </div>

                    <div class="customer-stat-card">
                        <div class="customer-stat-icon">₫</div>
                        <div>
                            <span>Tổng chi tiêu</span>
                            <h3>
                                <fmt:formatNumber
                                    value="${customer.totalSpent}"
                                    type="number"
                                    maxFractionDigits="0"/> đ
                            </h3>
                        </div>
                    </div>

                </div>

                <!-- ACTIONS -->

                <div class="customer-detail-card">

                    <h3>Quản lý tài khoản</h3>

                    <p class="customer-action-description">
                        Trạng thái tài khoản ảnh hưởng đến khả năng đăng nhập
                        của khách hàng.
                    </p>

                    <div class="customer-action-buttons">

                        <a href="${pageContext.request.contextPath}/admin/customers?action=history&id=${customer.id}"
                           class="customer-btn-primary">
                            Xem lịch sử đơn hàng
                        </a>

                        <c:choose>

                            <c:when test="${customer.status == 'ACTIVE'}">

                                <form method="post"
                                      action="${pageContext.request.contextPath}/admin/customers"
                                      onsubmit="return confirm('Bạn có chắc muốn khóa tài khoản này?');">

                                    <input type="hidden"
                                           name="action"
                                           value="lock">

                                    <input type="hidden"
                                           name="id"
                                           value="${customer.id}">

                                    <button type="submit"
                                            class="customer-btn-danger">
                                        Khóa tài khoản
                                    </button>

                                </form>

                            </c:when>

                            <c:otherwise>

                                <form method="post"
                                      action="${pageContext.request.contextPath}/admin/customers">

                                    <input type="hidden"
                                           name="action"
                                           value="unlock">

                                    <input type="hidden"
                                           name="id"
                                           value="${customer.id}">

                                    <button type="submit"
                                            class="customer-btn-primary">
                                        Mở khóa tài khoản
                                    </button>

                                </form>

                            </c:otherwise>

                        </c:choose>

                    </div>

                </div>

            </div>

            <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

        </div>

    </body>
</html>