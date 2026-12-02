<%-- 
    Document   : general
    Created on : Nov 30, 2026, 6:28:54 PM
    Author     : Admin
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cài đặt hệ thống | Vibe Café</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/admin.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/system-admin.css">
    </head>
    <body>

        <jsp:include page="/WEB-INF/views/layout/sidebar.jsp" />

        <div class="admin-main">
            <jsp:include page="/WEB-INF/views/layout/navbar.jsp" />

            <div class="system-page">

                <div class="system-header">
                    <h1>Cài đặt hệ thống</h1>
                    <p>Quản lý thông tin và cấu hình website Vibe Café.</p>
                </div>

                <c:if test="${param.success == '1'}">
                    <div class="system-success">
                        Cập nhật cấu hình thành công.
                    </div>
                </c:if>

                <c:if test="${not empty error}">
                    <div class="system-error">
                        <c:out value="${error}"/>
                    </div>
                </c:if>

                <div class="system-card">

                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/settings">

                        <div class="system-section">
                            <h3>Thông tin website</h3>

                            <div class="system-form-grid">

                                <div class="system-form-group">
                                    <label>Tên website</label>
                                    <input type="text"
                                           name="site_name"
                                           value="<c:out value='${settingsMap.site_name}'/>"
                                           required>
                                </div>

                                <div class="system-form-group">
                                    <label>Email</label>
                                    <input type="email"
                                           name="site_email"
                                           value="<c:out value='${settingsMap.site_email}'/>">
                                </div>

                                <div class="system-form-group">
                                    <label>Hotline</label>
                                    <input type="text"
                                           name="site_phone"
                                           value="<c:out value='${settingsMap.site_phone}'/>">
                                </div>

                                <div class="system-form-group">
                                    <label>Địa chỉ</label>
                                    <input type="text"
                                           name="site_address"
                                           value="<c:out value='${settingsMap.site_address}'/>">
                                </div>

                            </div>
                        </div>

                        <div class="system-section">
                            <h3>Cấu hình cửa hàng</h3>

                            <div class="system-form-grid">

                                <div class="system-form-group">
                                    <label>Phí vận chuyển mặc định (VNĐ)</label>
                                    <input type="number"
                                           name="shipping_fee"
                                           value="<c:out value='${settingsMap.shipping_fee}'/>"
                                           min="0">
                                </div>

                            </div>
                        </div>

                        <div class="system-section">
                            <h3>Trạng thái website</h3>

                            <div class="system-form-group">

                                <label class="system-switch-label">
                                    <input type="checkbox"
                                           name="maintenance_mode"
                                           value="true"
                                           ${settingsMap.maintenance_mode == 'true' ? 'checked' : ''}>
                                    <span>Chế độ bảo trì</span>
                                </label>

                                <p class="system-description">
                                    Bật chế độ bảo trì để hạn chế truy cập
                                    website khách hàng. Chức năng áp dụng
                                    cần được triển khai riêng ở Filter.
                                </p>

                            </div>
                        </div>

                        <div class="system-form-actions">

                            <button type="submit" class="system-save-btn">
                                Lưu cấu hình
                            </button>

                        </div>

                    </form>

                </div>

            </div>

            <jsp:include page="/WEB-INF/views/layout/footer.jsp" />
        </div>

    </body>
</html>