<%-- 
    Document   : detail
    Created on : Nov 30, 2026, 5:44:57 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">

    <head>

        <meta charset="UTF-8">
        <title>Chi tiết thanh toán | Vibe Café</title>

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

                            <h1>Chi tiết thanh toán</h1>

                            <p>
                                Mã đơn:
                                <strong>
                                    <c:out value="${payment.orderCode}"/>
                                </strong>
                            </p>

                        </div>

                        <a class="btn-secondary"
                           href="${pageContext.request.contextPath}/admin/payments">
                            Quay lại
                        </a>

                    </div>

                    <c:if test="${param.success == 'confirmed'}">

                        <div class="alert-success">
                            Đã xác nhận thanh toán.
                        </div>

                    </c:if>

                    <c:if test="${param.error == 'confirm'}">

                        <div class="alert-error">
                            Không thể xác nhận thanh toán.
                            Giao dịch có thể đã được cập nhật.
                        </div>

                    </c:if>

                    <section class="payment-panel">

                        <h2>Thông tin thanh toán</h2>

                        <div class="info-row">
                            <label>Mã đơn hàng</label>
                            <span>
                                <c:out value="${payment.orderCode}"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Khách hàng</label>
                            <span>
                                <c:out value="${payment.recipientName}"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Phương thức</label>
                            <span>
                                <c:out value="${payment.paymentMethod}"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Mã giao dịch</label>
                            <span>
                                <c:out value="${payment.transactionCode}"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Số tiền</label>
                            <span class="money">

                                <fmt:formatNumber
                                    value="${payment.amount}"
                                    type="number"
                                    groupingUsed="true"/>
                                ₫

                            </span>
                        </div>

                        <div class="info-row">
                            <label>Trạng thái</label>
                            <span>
                                <c:out value="${payment.status}"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Ngày thanh toán</label>
                            <span>
                                <fmt:formatDate
                                    value="${payment.paidAt}"
                                    pattern="dd/MM/yyyy HH:mm"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Người xác nhận</label>
                            <span>
                                <c:out value="${payment.confirmedByName}"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Ngày xác nhận</label>
                            <span>
                                <fmt:formatDate
                                    value="${payment.confirmedAt}"
                                    pattern="dd/MM/yyyy HH:mm"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Ghi chú</label>
                            <span>
                                <c:out value="${payment.note}"/>
                            </span>
                        </div>

                    </section>

                    <section class="payment-panel">

                        <h2>Thao tác</h2>

                        <c:if test="${payment.status == 'PENDING'}">

                            <form method="POST"
                                  action="${pageContext.request.contextPath}/admin/payments">

                                <input type="hidden"
                                       name="action"
                                       value="confirm">

                                <input type="hidden"
                                       name="id"
                                       value="${payment.id}">

                                <div class="form-group">

                                    <label for="note">
                                        Ghi chú đối soát
                                    </label>

                                    <textarea id="note"
                                              name="note"
                                              maxlength="500"
                                              rows="3"
                                              placeholder="Thông tin đối soát"></textarea>

                                </div>

                                <p class="sub-text">
                                    Chỉ xác nhận sau khi đã kiểm tra
                                    giao dịch thực tế.
                                </p>

                                <button type="submit"
                                        class="btn-primary"
                                        onclick="return confirm('Xác nhận giao dịch đã thanh toán thực tế?')">

                                    Xác nhận đã thanh toán

                                </button>

                            </form>

                        </c:if>

                        <c:if test="${payment.status != 'PENDING'}">

                            <div class="alert-info">
                                Giao dịch không còn ở trạng thái chờ thanh toán.
                            </div>

                        </c:if>

                    </section>

                </main>

                <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

            </div>

        </div>

    </body>
</html>