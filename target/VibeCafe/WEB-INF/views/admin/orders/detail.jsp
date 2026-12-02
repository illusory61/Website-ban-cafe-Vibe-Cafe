<%-- 
    Document   : detail
    Created on : Nov 30, 2026, 5:00:13 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">

    <head>

        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <title>Chi tiết đơn hàng | Vibe Café</title>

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

                            <h1>Chi tiết đơn hàng</h1>

                            <p>
                                Đơn hàng:
                                <strong>
                                    <c:out value="${order.orderCode}"/>
                                </strong>
                            </p>

                        </div>

                        <a class="btn-secondary"
                           href="${pageContext.request.contextPath}/admin/orders">
                            Quay lại
                        </a>

                    </div>

                    <!-- MESSAGE -->

                    <c:if test="${param.success == 'updated'}">

                        <div class="alert-success">
                            Cập nhật trạng thái đơn hàng thành công.
                        </div>

                    </c:if>

                    <c:if test="${param.error == 'transition'}">

                        <div class="alert-error">
                            Trạng thái mới không hợp lệ hoặc đơn hàng
                            đã được cập nhật bởi một thao tác khác.
                        </div>

                    </c:if>

                    <c:if test="${param.error == 'invalid'}">

                        <div class="alert-error">
                            Dữ liệu cập nhật không hợp lệ.
                        </div>

                    </c:if>

                    <div class="detail-grid">

                        <!-- CUSTOMER -->

                        <section class="order-panel">

                            <h2>Thông tin khách hàng</h2>

                            <div class="info-row">
                                <label>Người nhận</label>
                                <span>
                                    <c:out value="${order.recipientName}"/>
                                </span>
                            </div>

                            <div class="info-row">
                                <label>Số điện thoại</label>
                                <span>
                                    <c:out value="${order.phone}"/>
                                </span>
                            </div>

                            <div class="info-row">
                                <label>Email</label>
                                <span>
                                    <c:out value="${order.customerEmail}"/>
                                </span>
                            </div>

                            <div class="info-row">
                                <label>Địa chỉ giao hàng</label>
                                <span>
                                    <c:out value="${order.shippingAddress}"/>
                                </span>
                            </div>

                            <div class="info-row">
                                <label>Ngày đặt</label>
                                <span>
                                    <fmt:formatDate
                                        value="${order.createdAt}"
                                        pattern="dd/MM/yyyy HH:mm"/>
                                </span>
                            </div>

                            <div class="info-row">
                                <label>Ghi chú khách hàng</label>
                                <span>
                                    <c:out value="${order.customerNote}"/>
                                </span>
                            </div>

                        </section>

                        <!-- PAYMENT -->

                        <section class="order-panel">

                            <h2>Thanh toán</h2>

                            <div class="info-row">
                                <label>Phương thức</label>
                                <span>
                                    <c:out value="${order.paymentMethod}"/>
                                </span>
                            </div>

                            <div class="info-row">
                                <label>Trạng thái thanh toán</label>
                                <span>
                                    <c:out value="${order.paymentStatus}"/>
                                </span>
                            </div>

                            <div class="info-row">
                                <label>Trạng thái đơn</label>
                                <span class="status-badge
                                      ${order.status == 'PENDING' ? 'status-pending' :
                                        order.status == 'CONFIRMED' ? 'status-confirmed' :
                                        order.status == 'PROCESSING' ? 'status-processing' :
                                        order.status == 'SHIPPING' ? 'status-shipping' :
                                        order.status == 'COMPLETED' ? 'status-completed' :
                                        'status-cancelled'}">

                                    <c:out value="${order.status}"/>

                                </span>
                            </div>

                            <div class="info-row">
                                <label>Ghi chú Admin</label>
                                <span>
                                    <c:out value="${order.adminNote}"/>
                                </span>
                            </div>

                        </section>

                    </div>

                    <!-- PRODUCTS -->

                    <section class="order-panel">

                        <h2>Sản phẩm trong đơn hàng</h2>

                        <div class="table-responsive">

                            <table class="order-table">

                                <thead>

                                    <tr>
                                        <th>Sản phẩm</th>
                                        <th>SKU</th>
                                        <th>Giá</th>
                                        <th>Số lượng</th>
                                        <th>Thành tiền</th>
                                    </tr>

                                </thead>

                                <tbody>

                                    <c:forEach var="item" items="${order.items}">

                                        <tr>

                                            <td>

                                                <strong>
                                                    <c:out value="${item.productName}"/>
                                                </strong>

                                                <div class="sub-text">
                                                    <c:out value="${item.variantName}"/>
                                                </div>

                                            </td>

                                            <td>
                                                <c:out value="${item.sku}"/>
                                            </td>

                                            <td class="money">

                                                <fmt:formatNumber
                                                    value="${item.unitPrice}"
                                                    type="number"
                                                    groupingUsed="true"/>
                                                ₫

                                            </td>

                                            <td>
                                                ${item.quantity}
                                            </td>

                                            <td class="money">

                                                <fmt:formatNumber
                                                    value="${item.subtotal}"
                                                    type="number"
                                                    groupingUsed="true"/>
                                                ₫

                                            </td>

                                        </tr>

                                    </c:forEach>

                                </tbody>

                            </table>

                        </div>

                        <div class="order-total-box">

                            <div>
                                <span>Tổng tiền hàng</span>

                                <strong>
                                    <fmt:formatNumber
                                        value="${order.subtotal}"
                                        type="number"
                                        groupingUsed="true"/>
                                    ₫
                                </strong>
                            </div>

                            <div>
                                <span>Giảm giá</span>

                                <strong>
                                    -
                                    <fmt:formatNumber
                                        value="${order.discountAmount}"
                                        type="number"
                                        groupingUsed="true"/>
                                    ₫
                                </strong>
                            </div>

                            <div>
                                <span>Phí vận chuyển</span>

                                <strong>
                                    <fmt:formatNumber
                                        value="${order.shippingFee}"
                                        type="number"
                                        groupingUsed="true"/>
                                    ₫
                                </strong>
                            </div>

                            <div class="total-final">

                                <span>Tổng thanh toán</span>

                                <strong>
                                    <fmt:formatNumber
                                        value="${order.totalAmount}"
                                        type="number"
                                        groupingUsed="true"/>
                                    ₫
                                </strong>

                            </div>

                        </div>

                    </section>

                    <!-- UPDATE STATUS -->

                    <section class="order-panel">

                        <h2>Cập nhật trạng thái</h2>

                        <c:choose>

                            <c:when test="${order.status == 'COMPLETED'
                                            || order.status == 'CANCELLED'}">

                                    <div class="alert-info">
                                        Đơn hàng đã kết thúc.
                                        Không thể thay đổi trạng thái theo quy trình hiện tại.
                                    </div>

                            </c:when>

                            <c:otherwise>

                                <form method="POST"
                                      action="${pageContext.request.contextPath}/admin/orders"
                                      class="status-form">

                                    <input type="hidden"
                                           name="action"
                                           value="updateStatus">

                                    <input type="hidden"
                                           name="id"
                                           value="${order.id}">

                                    <div class="form-group">

                                        <label for="status">
                                            Trạng thái mới
                                        </label>

                                        <select name="status"
                                                id="status"
                                                required>

                                            <c:if test="${order.status == 'PENDING'}">

                                                <option value="CONFIRMED">
                                                    Xác nhận đơn
                                                </option>

                                                <option value="CANCELLED">
                                                    Hủy đơn
                                                </option>

                                            </c:if>

                                            <c:if test="${order.status == 'CONFIRMED'}">

                                                <option value="PROCESSING">
                                                    Chuyển sang xử lý
                                                </option>

                                                <option value="CANCELLED">
                                                    Hủy đơn
                                                </option>

                                            </c:if>

                                            <c:if test="${order.status == 'PROCESSING'}">

                                                <option value="SHIPPING">
                                                    Chuyển sang giao hàng
                                                </option>

                                                <option value="CANCELLED">
                                                    Hủy đơn
                                                </option>

                                            </c:if>

                                            <c:if test="${order.status == 'SHIPPING'}">

                                                <option value="COMPLETED">
                                                    Hoàn thành
                                                </option>

                                            </c:if>

                                        </select>

                                    </div>

                                    <div class="form-group">

                                        <label for="note">
                                            Ghi chú cập nhật
                                        </label>

                                        <textarea id="note"
                                                  name="note"
                                                  rows="3"
                                                  maxlength="500"
                                                  placeholder="Nhập ghi chú cập nhật trạng thái"></textarea>

                                    </div>

                                    <button type="submit"
                                            class="btn-primary"
                                            onclick="return confirm('Xác nhận cập nhật trạng thái đơn hàng?')">

                                        Cập nhật trạng thái

                                    </button>

                                </form>

                            </c:otherwise>

                        </c:choose>

                        <a class="btn-secondary"
                           href="${pageContext.request.contextPath}/admin/orders?action=history&id=${order.id}">

                            Xem lịch sử trạng thái

                        </a>

                    </section>

                </main>

                <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

            </div>

        </div>

    </body>
</html>