<%-- 
    Document   : detail
    Created on : Nov 30, 2026, 5:46:09 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">

    <head>

        <meta charset="UTF-8">
        <title>Chi tiết vận chuyển | Vibe Café</title>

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

                            <h1>Chi tiết vận chuyển</h1>

                            <p>
                                Mã đơn:
                                <strong>
                                    <c:out value="${shipment.orderCode}"/>
                                </strong>
                            </p>

                        </div>

                        <a class="btn-secondary"
                           href="${pageContext.request.contextPath}/admin/shipments">
                            Quay lại
                        </a>

                    </div>

                    <c:if test="${param.success == 'info'}">

                        <div class="alert-success">
                            Cập nhật thông tin vận chuyển thành công.
                        </div>

                    </c:if>

                    <c:if test="${param.success == 'status'}">

                        <div class="alert-success">
                            Cập nhật trạng thái vận chuyển thành công.
                        </div>

                    </c:if>

                    <c:if test="${param.error == 'info'
                                  || param.error == 'status'}">

                          <div class="alert-error">
                              Không thể cập nhật vận đơn.
                              Kiểm tra trạng thái và dữ liệu.
                          </div>

                    </c:if>

                    <section class="shipment-panel">

                        <h2>Thông tin người nhận</h2>

                        <div class="info-row">
                            <label>Người nhận</label>
                            <span>
                                <c:out value="${shipment.recipientName}"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Số điện thoại</label>
                            <span>
                                <c:out value="${shipment.phone}"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Địa chỉ</label>
                            <span>
                                <c:out value="${shipment.shippingAddress}"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Mã đơn</label>
                            <span>
                                <c:out value="${shipment.orderCode}"/>
                            </span>
                        </div>

                    </section>

                    <!-- UPDATE INFORMATION -->

                    <section class="shipment-panel">

                        <h2>Thông tin vận đơn</h2>

                        <form method="POST"
                              action="${pageContext.request.contextPath}/admin/shipments"
                              class="shipment-form">

                            <input type="hidden"
                                   name="action"
                                   value="updateInfo">

                            <input type="hidden"
                                   name="id"
                                   value="${shipment.id}">

                            <div class="form-group">

                                <label>Đơn vị vận chuyển</label>

                                <input type="text"
                                       name="carrier"
                                       maxlength="100"
                                       value="<c:out value='${shipment.carrier}'/>"
                                       required>

                            </div>

                            <div class="form-group">

                                <label>Mã vận đơn</label>

                                <input type="text"
                                       name="trackingNumber"
                                       maxlength="100"
                                       value="<c:out value='${shipment.trackingNumber}'/>">

                            </div>

                            <div class="form-group">

                                <label>Phí vận chuyển</label>

                                <input type="number"
                                       name="shippingFee"
                                       min="0"
                                       step="0.01"
                                       value="${shipment.shippingFee}"
                                       required>

                            </div>

                            <div class="form-group">

                                <label>Ghi chú</label>

                                <textarea name="note"
                                          maxlength="500"
                                          rows="3"><c:out value="${shipment.shippingNote}"/></textarea>

                            </div>

                            <button type="submit"
                                    class="btn-primary">

                                Cập nhật thông tin

                            </button>

                        </form>

                    </section>

                    <!-- STATUS -->

                    <section class="shipment-panel">

                        <h2>Trạng thái vận chuyển</h2>

                        <div class="info-row">
                            <label>Trạng thái hiện tại</label>
                            <span>
                                <c:out value="${shipment.shippingStatus}"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Ngày bàn giao</label>
                            <span>
                                <fmt:formatDate
                                    value="${shipment.shippedAt}"
                                    pattern="dd/MM/yyyy HH:mm"/>
                            </span>
                        </div>

                        <div class="info-row">
                            <label>Ngày giao thành công</label>
                            <span>
                                <fmt:formatDate
                                    value="${shipment.deliveredAt}"
                                    pattern="dd/MM/yyyy HH:mm"/>
                            </span>
                        </div>

                        <c:if test="${shipment.shippingStatus != 'DELIVERED'
                                      && shipment.shippingStatus != 'RETURNED'}">

                              <form method="POST"
                                    action="${pageContext.request.contextPath}/admin/shipments"
                                    class="shipment-form">

                                  <input type="hidden"
                                         name="action"
                                         value="updateStatus">

                                  <input type="hidden"
                                         name="id"
                                         value="${shipment.id}">

                                  <div class="form-group">

                                      <label>Trạng thái mới</label>

                                      <select name="status" required>

                                          <c:if test="${shipment.shippingStatus == 'PREPARING'}">
                                              <option value="READY">
                                                  Sẵn sàng bàn giao
                                              </option>
                                          </c:if>

                                          <c:if test="${shipment.shippingStatus == 'READY'}">
                                              <option value="SHIPPED">
                                                  Đã bàn giao
                                              </option>
                                          </c:if>

                                          <c:if test="${shipment.shippingStatus == 'SHIPPED'}">
                                              <option value="IN_TRANSIT">
                                                  Đang vận chuyển
                                              </option>

                                              <option value="FAILED">
                                                  Giao thất bại
                                              </option>
                                          </c:if>

                                          <c:if test="${shipment.shippingStatus == 'IN_TRANSIT'}">
                                              <option value="DELIVERED">
                                                  Đã giao thành công
                                              </option>

                                              <option value="FAILED">
                                                  Giao thất bại
                                              </option>
                                          </c:if>

                                          <c:if test="${shipment.shippingStatus == 'FAILED'}">
                                              <option value="READY">
                                                  Chuẩn bị giao lại
                                              </option>

                                              <option value="RETURNED">
                                                  Đã trả hàng
                                              </option>
                                          </c:if>

                                      </select>

                                  </div>

                                  <div class="form-group">

                                      <label>Ghi chú trạng thái</label>

                                      <textarea name="note"
                                                maxlength="500"
                                                rows="3"></textarea>

                                  </div>

                                  <button type="submit"
                                          class="btn-primary"
                                          onclick="return confirm('Cập nhật trạng thái vận chuyển?')">

                                      Cập nhật trạng thái

                                  </button>

                              </form>

                        </c:if>

                        <a class="btn-secondary"
                           href="${pageContext.request.contextPath}/admin/shipments?action=history&id=${shipment.id}">

                            Xem lịch sử vận chuyển

                        </a>

                    </section>

                </main>

                <jsp:include page="/WEB-INF/views/layout/footer.jsp" />

            </div>

        </div>

    </body>
</html>