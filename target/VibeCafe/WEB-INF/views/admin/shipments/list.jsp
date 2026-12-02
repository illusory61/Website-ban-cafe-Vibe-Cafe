<%-- 
    Document   : list
    Created on : Nov 30, 2026, 5:45:51 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">

    <head>

        <meta charset="UTF-8">
        <title>Quản lý vận chuyển | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/shipment-admin.css">

    </head>

    <body>

        <div class="admin-layout">

            <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

            <div class="admin-main">

                <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

                <main class="shipment-content">

                    <div class="page-header">

                        <div>
                            <h1>Quản lý vận chuyển</h1>
                            <p>Quản lý giao hàng và thông tin vận đơn.</p>
                        </div>

                    </div>

                    <c:if test="${param.success == 'created'}">

                        <div class="alert-success">
                            Tạo thông tin vận chuyển thành công.
                        </div>

                    </c:if>

                    <c:if test="${param.success == 'failed'}">

                        <div class="alert-error">
                            Không thể tạo thông tin vận chuyển.
                            Đơn hàng có thể đã có vận đơn.
                        </div>

                    </c:if>

                    <c:if test="${param.error == 'invalid'}">

                        <div class="alert-error">
                            Dữ liệu không hợp lệ.
                        </div>

                    </c:if>

                    <!-- STATISTICS -->

                    <div class="shipment-stats">

                        <div class="stat-card">
                            <span>Chuẩn bị hàng</span>
                            <h2>${preparing}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Sẵn sàng</span>
                            <h2>${ready}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Đã bàn giao</span>
                            <h2>${shipped}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Đang vận chuyển</span>
                            <h2>${transit}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Đã giao</span>
                            <h2>${delivered}</h2>
                        </div>

                        <div class="stat-card">
                            <span>Giao thất bại</span>
                            <h2>${failed}</h2>
                        </div>

                    </div>

                    <!-- CREATE SHIPMENT -->

                    <section class="shipment-panel">

                        <h2>Tạo thông tin vận chuyển</h2>

                        <p class="sub-text">
                            Nhập ID đơn hàng đã được xử lý và thông tin vận chuyển.
                            Hệ thống không tự xác minh điều kiện giao hàng.
                        </p>

                        <form method="POST"
                              action="${pageContext.request.contextPath}/admin/shipments"
                              class="shipment-form">

                            <input type="hidden"
                                   name="action"
                                   value="create">

                            <div class="form-group">

                                <label>ID đơn hàng</label>

                                <input type="number"
                                       name="orderId"
                                       min="1"
                                       required
                                       placeholder="ID đơn hàng trong database">

                            </div>

                            <div class="form-group">

                                <label>Đơn vị vận chuyển</label>

                                <input type="text"
                                       name="carrier"
                                       maxlength="100"
                                       required
                                       placeholder="Ví dụ: Giao hàng nội bộ">

                            </div>

                            <div class="form-group">

                                <label>Mã vận đơn</label>

                                <input type="text"
                                       name="trackingNumber"
                                       maxlength="100"
                                       placeholder="Mã vận đơn">

                            </div>

                            <div class="form-group">

                                <label>Phí vận chuyển</label>

                                <input type="number"
                                       name="shippingFee"
                                       min="0"
                                       step="0.01"
                                       value="0"
                                       required>

                            </div>

                            <div class="form-group">

                                <label>Ghi chú</label>

                                <textarea name="note"
                                          maxlength="500"
                                          rows="2"></textarea>

                            </div>

                            <button type="submit"
                                    class="btn-primary"
                                    onclick="return confirm('Tạo thông tin vận chuyển cho đơn hàng?')">

                                Tạo vận đơn

                            </button>

                        </form>

                    </section>

                    <!-- FILTER -->

                    <section class="shipment-panel">

                        <form method="GET"
                              action="${pageContext.request.contextPath}/admin/shipments"
                              class="filter-form">

                            <input type="text"
                                   name="keyword"
                                   value="<c:out value='${keyword}'/>"
                                   placeholder="Mã đơn, người nhận, SĐT, mã vận đơn">

                            <select name="status">

                                <option value="">Tất cả trạng thái</option>

                                <option value="PREPARING"
                                        ${status == 'PREPARING' ? 'selected' : ''}>
                                    Chuẩn bị
                                </option>

                                <option value="READY"
                                        ${status == 'READY' ? 'selected' : ''}>
                                    Sẵn sàng
                                </option>

                                <option value="SHIPPED"
                                        ${status == 'SHIPPED' ? 'selected' : ''}>
                                    Đã bàn giao
                                </option>

                                <option value="IN_TRANSIT"
                                        ${status == 'IN_TRANSIT' ? 'selected' : ''}>
                                    Đang vận chuyển
                                </option>

                                <option value="DELIVERED"
                                        ${status == 'DELIVERED' ? 'selected' : ''}>
                                    Đã giao
                                </option>

                                <option value="FAILED"
                                        ${status == 'FAILED' ? 'selected' : ''}>
                                    Giao thất bại
                                </option>

                                <option value="RETURNED"
                                        ${status == 'RETURNED' ? 'selected' : ''}>
                                    Đã trả hàng
                                </option>

                            </select>

                            <button type="submit"
                                    class="btn-primary">
                                Tìm kiếm
                            </button>

                            <a class="btn-secondary"
                               href="${pageContext.request.contextPath}/admin/shipments">
                                Làm mới
                            </a>

                        </form>

                    </section>

                    <!-- TABLE -->

                    <section class="shipment-panel">

                        <div class="table-responsive">

                            <table class="shipment-table">

                                <thead>

                                    <tr>
                                        <th>Mã đơn</th>
                                        <th>Người nhận</th>
                                        <th>Địa chỉ</th>
                                        <th>Đơn vị vận chuyển</th>
                                        <th>Mã vận đơn</th>
                                        <th>Trạng thái</th>
                                        <th>Phí ship</th>
                                        <th>Thao tác</th>
                                    </tr>

                                </thead>

                                <tbody>

                                <c:choose>

                                    <c:when test="${empty shipments}">

                                        <tr>
                                            <td colspan="8" class="empty-row">
                                                Không có vận đơn.
                                            </td>
                                        </tr>

                                    </c:when>

                                    <c:otherwise>

                                        <c:forEach var="s" items="${shipments}">

                                            <tr>

                                                <td>
                                                    <strong>
                                                        <c:out value="${s.orderCode}"/>
                                                    </strong>
                                                </td>

                                                <td>

                                            <c:out value="${s.recipientName}"/>

                                            <div class="sub-text">
                                                <c:out value="${s.phone}"/>
                                            </div>

                                            </td>

                                            <td>
                                            <c:out value="${s.shippingAddress}"/>
                                            </td>

                                            <td>
                                            <c:out value="${s.carrier}"/>
                                            </td>

                                            <td>
                                            <c:out value="${s.trackingNumber}"/>
                                            </td>

                                            <td>

                                                <span class="shipment-status">

                                                    <c:out value="${s.shippingStatus}"/>

                                                </span>

                                            </td>

                                            <td class="money">

                                            <fmt:formatNumber
                                                value="${s.shippingFee}"
                                                type="number"
                                                groupingUsed="true"/>
                                            ₫

                                            </td>

                                            <td>

                                                <a class="btn-view"
                                                   href="${pageContext.request.contextPath}/admin/shipments?action=detail&id=${s.id}">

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
                                       href="${pageContext.request.contextPath}/admin/shipments?keyword=${keyword}&status=${status}&page=${p}">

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